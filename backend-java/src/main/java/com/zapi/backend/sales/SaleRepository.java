package com.zapi.backend.sales;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla Sale.
 *
 * "join fetch" trae en la MISMA consulta las relaciones (items, producto, pago), evitando el
 * problema N+1 (una consulta extra por cada venta).
 */
public interface SaleRepository extends JpaRepository<Sale, Integer> {

    // Venta con sus items (la usa el webhook para descontar stock).
    @Query("SELECT s FROM Sale s LEFT JOIN FETCH s.items WHERE s.id = :id")
    Optional<Sale> findByIdWithItems(@Param("id") Integer id);

    /**
     * Historial de un día: ventas PAID cuyo pago ocurrió en [from, to) (UTC),
     * ordenadas por fecha de pago (más reciente primero).
     */
    @Query("""
        SELECT DISTINCT s FROM Sale s
        JOIN FETCH s.payment p
        LEFT JOIN FETCH s.items i
        LEFT JOIN FETCH i.product
        WHERE s.status = com.zapi.backend.sales.SaleStatus.PAID
          AND p.createdAt >= :from AND p.createdAt < :to
        ORDER BY p.createdAt DESC
        """)
    List<Sale> findPaidSalesHistoryBetween(@Param("from") LocalDateTime from,
                                           @Param("to") LocalDateTime to);

    /**
     * Ventas con un estado dado, creadas en el rango [from, to) (fechas UTC), con sus items.
     * Base de las estadísticas por día / mes.
     */
    @Query("""
            SELECT DISTINCT s FROM Sale s
            LEFT JOIN FETCH s.items i
            LEFT JOIN FETCH i.product
            WHERE s.status = :status AND s.createdAt >= :from AND s.createdAt < :to
            ORDER BY s.createdAt ASC
            """)
    List<Sale> findWithItemsByStatusBetween(@Param("status") SaleStatus status,
                                            @Param("from") LocalDateTime from,
                                            @Param("to") LocalDateTime to);

    // Todas las ventas pagadas con items y productos (estadísticas generales heredadas de Node).
    @Query("""
            SELECT DISTINCT s FROM Sale s
            LEFT JOIN FETCH s.items i
            LEFT JOIN FETCH i.product
            WHERE s.status = :status
            ORDER BY s.createdAt ASC
            """)
    List<Sale> findAllWithItemsByStatus(@Param("status") SaleStatus status);

    /**
     * Cantidad de ventas por estado en el rango. Devuelve filas [SaleStatus, Long].
     */
    @Query("""
            SELECT s.status, COUNT(s) FROM Sale s
            WHERE s.createdAt >= :from AND s.createdAt < :to
            GROUP BY s.status
            """)
    List<Object[]> countByStatusBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
