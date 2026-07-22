package com.intern.omniorderhub.domain.product.repository;

import com.intern.omniorderhub.domain.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    Page<Product> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
            String name, String code, Pageable pageable);

    List<Product> findByStockQuantityLessThan(Integer threshold);

    boolean existsByCode(String code);

    java.util.Optional<Product> findByCode(String code);

    @Query("""
        SELECT p.id, p.name, SUM(oi.quantity) as totalSold 
        FROM OrderItem oi 
        JOIN oi.product p 
        GROUP BY p.id, p.name 
        ORDER BY totalSold DESC 
        LIMIT :limit
    """)
    List<Object[]> findTopSellingProducts(@Param("limit") int limit);

}
