package com.zapi.backend.controller;

import com.zapi.backend.dto.ProductUpdateDTO;
import com.zapi.backend.entity.Product;
import com.zapi.backend.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST (Controller).
 * Es la puerta de entrada de la API. Recibe las peticiones HTTP del cliente, 
 * llama al servicio correspondiente y devuelve la respuesta en formato JSON.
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

    /**
     * Endpoint HTTP GET (ej: GET http://localhost:8080/api/products).
     * Se activa cuando el cliente solicita la lista de productos. 
     * Llama al servicio, obtiene los datos y Spring los convierte a JSON automáticamente.
     */
    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/code/{code}")
    public Product getProduct (@PathVariable String code){
        return productService.getProduct(code);
    }

    @PostMapping
    public Product createProduct (@RequestBody Product product){
        return productService.createProduct(product);
    }

    @DeleteMapping("/{id}")
    public void deleteProduct (@PathVariable Integer id){
        productService.deleteProduct(id);
    }

    @PutMapping("/{id}")
    public Product updateProduct (@PathVariable Integer id, @RequestBody ProductUpdateDTO product){
        return productService.updateProduct(id, product);
    }

}