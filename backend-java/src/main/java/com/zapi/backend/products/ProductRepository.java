package com.zapi.backend.products;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Hereda de JpaRepository para obtener automáticamente métodos CRUD
 * (guardar, buscar, listar, eliminar) sin necesidad de escribir SQL manual.
 *
 * Los métodos "derivados" (findBy..., countBy...) se traducen a SQL leyendo su nombre.
 * Los métodos con @Query usan JPQL (consultas sobre las entidades, no sobre las tablas).
 */
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Spring Data JPA lee el nombre "findByCode" y automáticamente genera el SQL:
    // SELECT * FROM product WHERE code = ?
    //EL Optional es para en caso de que sea null
    Optional<Product> findByCode(String code);

    // --- CLIENTE ---

    // Productos activos con stock disponible (lo que ve el cliente). Equivale a findProducts() de Node.
    List<Product> findByIsActiveTrueAndStockGreaterThanEqual(Integer stock);

    // Producto activo por código. Equivale a findProductByCode() de Node.
    Optional<Product> findByCodeAndIsActiveTrue(String code);

    // Productos activos cuyos ids están en la lista (productos del carrito).
    List<Product> findByIdInAndIsActiveTrue(Collection<Integer> ids);

    // --- ADMINISTRADOR ---

    List<Product> findByIsActiveTrue();

    List<Product> findByStockGreaterThanEqual(Integer stock);

    List<Product> findByIsActiveFalse();

    Optional<Product> findByCodeAndIsActiveFalse(String code);

    // Productos activos por código (revisión de stock físico).
    List<Product> findByCodeInAndIsActiveTrue(Collection<String> codes);

    /**
     * Suma stock de forma ATÓMICA en la base (UPDATE ... SET stock = stock + ?).
     * Así no se pisa con un webhook que esté descontando stock al mismo tiempo.
     * clearAutomatically limpia el contexto para que la próxima lectura traiga el valor nuevo.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Product p SET p.stock = p.stock + :quantity WHERE p.code = :code")
    int incrementStock(@Param("code") String code, @Param("quantity") int quantity);

    /**
     * Descuenta stock SOLO si alcanza (WHERE stock >= cantidad). Devuelve cuántas filas cambió:
     * 0 significa que no había stock suficiente. Equivale a decreaseStock() de Node.
     * (No limpia el contexto de persistencia para no "soltar" la venta que el webhook está confirmando.)
     */
    @Modifying(flushAutomatically = true)
    @Query("UPDATE Product p SET p.stock = p.stock - :quantity WHERE p.id = :id AND p.stock >= :quantity")
    int decreaseStockIfAvailable(@Param("id") Integer id, @Param("quantity") int quantity);

    // --- ESTADÍSTICAS DE INVENTARIO (solo productos activos) ---

    long countByIsActiveTrueAndStock(Integer stock);

    long countByIsActiveTrueAndStockBetween(Integer min, Integer max);

    long countByIsActiveTrueAndStockGreaterThan(Integer stock);

    // Productos activos con stock menor o igual al indicado (stock bajo o agotado). Lo usa StatisticsService.
    List<Product> findByIsActiveTrueAndStockLessThanEqual(Integer stock);
}
