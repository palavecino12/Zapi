package com.zapi.backend.repository;

import com.zapi.backend.dto.statistics.CategoryRevenueDTO;
import com.zapi.backend.dto.statistics.TopProductDTO;
import com.zapi.backend.entity.SaleItem;
import com.zapi.backend.entity.SaleStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Consultas de agregación sobre SaleItem (estadísticas).
 *
 * "SELECT new ...DTO(...)" es una "constructor expression" de JPQL: la base hace el GROUP BY y la SUMA,
 * y Hibernate arma directamente el DTO de respuesta con el resultado.
 */
public interface SaleItemRepository extends JpaRepository<SaleItem, Integer> {

    // Productos más vendidos (por unidades) en el rango. El límite se pasa con Pageable.
    @Query("""
            SELECT new com.zapi.backend.dto.statistics.TopProductDTO(p.name, SUM(i.quantity))
            FROM SaleItem i JOIN i.sale s JOIN i.product p
            WHERE s.status = :status AND s.createdAt >= :from AND s.createdAt < :to
            GROUP BY p.id, p.name
            ORDER BY SUM(i.quantity) DESC, p.name ASC
            """)
    List<TopProductDTO> findTopProducts(@Param("status") SaleStatus status,
                                        @Param("from") LocalDateTime from,
                                        @Param("to") LocalDateTime to,
                                        Pageable pageable);

    // Ingresos por categoría = suma de (cantidad * precio al momento de la venta).
    @Query("""
            SELECT new com.zapi.backend.dto.statistics.CategoryRevenueDTO(p.category, SUM(i.quantity * i.priceAtSale))
            FROM SaleItem i JOIN i.sale s JOIN i.product p
            WHERE s.status = :status AND s.createdAt >= :from AND s.createdAt < :to
            GROUP BY p.category
            ORDER BY SUM(i.quantity * i.priceAtSale) DESC
            """)
    List<CategoryRevenueDTO> findRevenueByCategory(@Param("status") SaleStatus status,
                                                   @Param("from") LocalDateTime from,
                                                   @Param("to") LocalDateTime to);

    // ¿El producto tiene ventas? (impide borrarlo físicamente por la FK).
    boolean existsByProductId(Integer productId);
}
