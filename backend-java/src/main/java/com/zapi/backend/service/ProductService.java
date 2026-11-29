package com.zapi.backend.service;

import com.zapi.backend.entity.Product;
import com.zapi.backend.dto.ProductUpdateDTO;
import com.zapi.backend.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    // Referencia al repositorio. Es 'final' para garantizar inmutabilidad.
    private final ProductRepository productRepository;

    /**
     * Inyección de dependencias por constructor.
     * Spring Boot se encarga automáticamente de instanciar la aplicación, 
     * crear el repositorio y pasarlo como argumento aquí (Inversión de Control).
     * No es necesario usar la palabra clave 'new' de forma manual.
     */
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    //CRUD BASICO

    //Traer productos
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    //Traer un solo producto por code
    public Product getProduct(String code){
        return productRepository.findByCode(code).orElseThrow(() -> new RuntimeException("Producto con código " + code + " no encontrado"));
    }

    //Crear producto
    public Product createProduct (Product product){
        return productRepository.save(product);
    }

    //Eliminar producto
    public void deleteProduct (Integer id){
        productRepository.deleteById(id);
    }

    //Editar producto (solo el nombre y el precio)
    public Product updateProduct(Integer id, ProductUpdateDTO dto) {
        Product existingProduct = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Producto con ID " + id + " no encontrado"));

        existingProduct.setName(dto.getName());
        existingProduct.setPrice(dto.getPrice());

        return productRepository.save(existingProduct);
    }

}