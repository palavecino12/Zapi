package com.zapi.backend.products;

import com.zapi.backend.products.dto.ProductUpdateDTO;
import com.zapi.backend.products.dto.CreateProductRequest;
import com.zapi.backend.products.dto.ProductResponse;
import com.zapi.backend.shared.exception.ApiException;
import com.zapi.backend.sales.SaleItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lógica de negocio de los productos (equivalente a modules/product/service.ts de Node).
 *
 * Reglas principales:
 *  - El cliente solo ve productos ACTIVOS y con stock >= 1.
 *  - "Ocultar" un producto es un borrado lógico (isActive = false); se puede restaurar.
 *  - No puede haber dos productos con el mismo código.
 *
 * @Transactional: cada método público se ejecuta dentro de una transacción de base de datos.
 * Si se lanza una excepción, los cambios se deshacen (rollback).
 */
@Service
@Transactional
public class ProductService {

    // Referencia al repositorio. Es 'final' para garantizar inmutabilidad.
    private final ProductRepository productRepository;
    private final SaleItemRepository saleItemRepository;

    /**
     * Inyección de dependencias por constructor.
     * Spring Boot se encarga automáticamente de instanciar la aplicación,
     * crear el repositorio y pasarlo como argumento aquí (Inversión de Control).
     * No es necesario usar la palabra clave 'new' de forma manual.
     */
    public ProductService(ProductRepository productRepository, SaleItemRepository saleItemRepository) {
        this.productRepository = productRepository;
        this.saleItemRepository = saleItemRepository;
    }

    // ===================== CLIENTE =====================

    /** Productos activos con stock disponible (GET /api/products). */
    @Transactional(readOnly = true)
    public List<ProductResponse> getProducts() {
        return productRepository.findByIsActiveTrueAndStockGreaterThanEqual(1).stream()
                .map(ProductResponse::from)
                .toList();
    }

    /** Producto activo por código, para el escáner del cliente (GET /api/products/{code}). */
    @Transactional(readOnly = true)
    public ProductResponse getProductByCode(String code) {
        Product product = productRepository.findByCodeAndIsActiveTrue(code)
                .orElseThrow(() -> ApiException.notFound("Este producto no pertenece al negocio."));
        return ProductResponse.from(product);
    }

    // ===================== ADMINISTRADOR =====================

    //Traer productos (activos e inactivos y con stock mayor a cero) -> GET /api/products/all
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findByStockGreaterThanEqual(1).stream()
                .map(ProductResponse::from)
                .toList();
    }

    // Productos activos, con y sin stock -> GET /api/products/active
    @Transactional(readOnly = true)
    public List<ProductResponse> getActiveProducts() {
        return productRepository.findByIsActiveTrue().stream()
                .map(ProductResponse::from)
                .toList();
    }

    // Productos ocultos -> GET /api/products/inactive
    @Transactional(readOnly = true)
    public List<ProductResponse> getInactiveProducts() {
        return productRepository.findByIsActiveFalse().stream()
                .map(ProductResponse::from)
                .toList();
    }

    //Traer un solo producto por code, activo o inactivo -> GET /api/products/code/{code}
    @Transactional(readOnly = true)
    public ProductResponse getProduct(String code) {
        Product product = productRepository.findByCode(code)
                .orElseThrow(() -> ApiException.notFound("El producto no existe."));
        return ProductResponse.from(product);
    }

    //Crear producto -> POST /api/products
    public ProductResponse createProduct(CreateProductRequest.ProductData data) {
        // Validamos que no exista otro producto con el mismo código (activo u oculto).
        if (productRepository.findByCode(data.code()).isPresent()) {
            throw ApiException.conflict("El producto ya existe");
        }

        Product product = new Product(
                data.code(),
                data.name(),
                data.price(),
                data.stock(),
                data.category()
        );

        return ProductResponse.from(productRepository.save(product));
    }

    //Editar producto (solo el nombre y el precio) -> PUT /api/products/{code}
    public ProductResponse updateProduct(String code, ProductUpdateDTO dto) {
        Product existingProduct = productRepository.findByCodeAndIsActiveTrue(code)
                .orElseThrow(() -> ApiException.notFound("El producto no existe."));

        existingProduct.setName(dto.getName());
        existingProduct.setPrice(dto.getPrice());

        // No hace falta llamar a save(): el objeto está "administrado" por JPA dentro de la
        // transacción, y Hibernate detecta los cambios y hace el UPDATE al confirmar (dirty checking).
        return ProductResponse.from(existingProduct);
    }

    // Ocultar producto (borrado lógico) -> PATCH /api/products/{code}
    public ProductResponse hideProduct(String code) {
        Product product = productRepository.findByCodeAndIsActiveTrue(code)
                .orElseThrow(() -> ApiException.notFound("El producto no existe"));

        product.setIsActive(false);
        return ProductResponse.from(product);
    }

    // Recuperar un producto oculto -> PATCH /api/products/{code}/restore
    public ProductResponse restoreProduct(String code) {
        Product product = productRepository.findByCodeAndIsActiveFalse(code)
                .orElseThrow(() -> ApiException.notFound("El producto no existe o ya está activo."));

        product.setIsActive(true);
        return ProductResponse.from(product);
    }

    /**
     * Eliminar producto definitivamente -> DELETE /api/products/{id}
     * (endpoint de la versión inicial de Java; el frontend usa "ocultar").
     * Si el producto ya tiene ventas no se puede borrar, porque se perdería el historial.
     */
    public void deleteProduct(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("El producto no existe."));

        if (saleItemRepository.existsByProductId(product.getId())) {
            throw ApiException.conflict("No se puede eliminar un producto con ventas registradas. Ocultalo en su lugar.");
        }

        productRepository.delete(product);
    }
}
