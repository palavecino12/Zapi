package com.zapi.backend.products;

import com.zapi.backend.products.dto.ProductUpdateDTO;
import com.zapi.backend.shared.dto.MessageResponse;
import com.zapi.backend.products.dto.CreateProductRequest;
import com.zapi.backend.products.dto.ProductOperationResponse;
import com.zapi.backend.products.dto.ProductResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST (Controller).
 * Es la puerta de entrada de la API. Recibe las peticiones HTTP del cliente,
 * llama al servicio correspondiente y devuelve la respuesta en formato JSON.
 *
 * Las rutas y respuestas son las mismas que las del backend Node.js (que es lo que consume el frontend).
 * Qué rutas son públicas y cuáles son solo para ADMIN se define en config/SecurityConfig.
 */
@RestController//Le indica a Spring Boot que esta clase es un controlador web especializado en REST APIs.
// Esto significa que los datos que devuelvan sus métodos se van a transformar automáticamente en formato JSON para viajar por la web.

@RequestMapping("/api/products") // Define la ruta base: http://localhost:8080/api/products
public class ProductController {

    // Referencia al servicio que contiene la lógica de negocio. Es 'final' por seguridad e inmutabilidad.
    private final ProductService productService;

    /**
     * Inyección de dependencias por constructor.
     * Spring Boot se encarga automáticamente de instanciar y pasar el ProductService aquí.
     */
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // ===================== CLIENTE (públicas) =====================

    /**
     * Endpoint HTTP GET (ej: GET http://localhost:8080/api/products).
     * Devuelve los productos activos con stock disponible (lista del cliente).
     */
    @GetMapping
    public List<ProductResponse> getProducts() {
        return productService.getProducts();
    }

    /** GET /api/products/{code}: producto activo por código de barras (escáner del cliente). */
    @GetMapping("/{code}")
    public ProductResponse getProductByCode(@PathVariable String code) {
        return productService.getProductByCode(code);
    }

    // ===================== ADMINISTRADOR =====================

    /** GET /api/products/all: todos los productos, activos e inactivos. */
    @GetMapping("/all")
    public List<ProductResponse> getAllProducts() {
        return productService.getAllProducts();
    }

    /** GET /api/products/active: productos activos, incluidos los que no tienen stock. */
    @GetMapping("/active")
    public List<ProductResponse> getActiveProducts() {
        return productService.getActiveProducts();
    }

    /** GET /api/products/inactive: productos ocultos. */
    @GetMapping("/inactive")
    public List<ProductResponse> getInactiveProducts() {
        return productService.getInactiveProducts();
    }

    /** GET /api/products/code/{code}: producto por código, activo o inactivo (versión inicial de Java). */
    @GetMapping("/code/{code}")
    public ProductResponse getProduct(@PathVariable String code) {
        return productService.getProduct(code);
    }

    /**
     * POST /api/products: crea un producto.
     * @Valid dispara las validaciones del DTO; si fallan se responde 400 con el mensaje (GlobalExceptionHandler).
     * @ResponseStatus(CREATED) hace que la respuesta exitosa sea 201 en lugar de 200.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductOperationResponse createProduct(@Valid @RequestBody CreateProductRequest request) {
        ProductResponse product = productService.createProduct(request.product());
        return new ProductOperationResponse("Producto creado con éxito", product);
    }

    /** PUT /api/products/{code}: edita nombre y precio. */
    @PutMapping("/{code}")
    public ProductOperationResponse updateProduct(@PathVariable String code, @Valid @RequestBody ProductUpdateDTO product) {
        ProductResponse updated = productService.updateProduct(code, product);
        return new ProductOperationResponse("Producto editado con éxito", updated);
    }

    /** PATCH /api/products/{code}: oculta el producto (isActive = false). */
    @PatchMapping("/{code}")
    public ProductOperationResponse hideProduct(@PathVariable String code) {
        ProductResponse hidden = productService.hideProduct(code);
        return new ProductOperationResponse("Producto ocultado correctamente", hidden);
    }

    /** PATCH /api/products/{code}/restore: vuelve a activar un producto oculto. */
    @PatchMapping("/{code}/restore")
    public ProductOperationResponse restoreProduct(@PathVariable String code) {
        ProductResponse restored = productService.restoreProduct(code);
        return new ProductOperationResponse("Producto recuperado correctamente", restored);
    }

    /** DELETE /api/products/{id}: borrado definitivo, solo si el producto no tiene ventas (versión inicial de Java). */
    @DeleteMapping("/{id}")
    public MessageResponse deleteProduct(@PathVariable Integer id) {
        productService.deleteProduct(id);
        return new MessageResponse("Producto eliminado correctamente");
    }
}
