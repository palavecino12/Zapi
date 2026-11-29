
package com.zapi.backend.repository;

import com.zapi.backend.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Hereda de JpaRepository para obtener automáticamente métodos CRUD
 * (guardar, buscar, listar, eliminar) sin necesidad de escribir SQL manual.
 */

public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Spring Data JPA lee el nombre "findByCode" y automáticamente genera el SQL:
    // SELECT * FROM product WHERE code = ?
    //EL Optional es para en caso de que sea null
    Optional<Product> findByCode(String code);
}
