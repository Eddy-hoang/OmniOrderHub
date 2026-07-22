package com.intern.omniorderhub.domain.order.repository;

import com.intern.omniorderhub.domain.order.entity.Order;
import com.intern.omniorderhub.domain.shared.enums.OrderStatus;
import com.intern.omniorderhub.domain.shared.enums.SalesChannel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    Order findByOrderCode(String orderCode);

    Page<Order> findBySalesChannel(SalesChannel channel, Pageable pageable);

    Page<Order> findByCustomer_NameContainingIgnoreCaseOrOrderCodeContainingIgnoreCase(
            String customerName, String orderCode, Pageable pageable);

    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    Page<Order> findByStatusAndSalesChannel(OrderStatus status, SalesChannel channel, Pageable pageable);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt >= :startDate")
    Long countOrdersFromDate(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.createdAt >= :startDate AND o.status != 'CANCELLED'")
    BigDecimal sumRevenueFromDate(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status")
    List<Object[]> countOrdersByStatus();

    @Query("SELECT o.salesChannel, COUNT(o) FROM Order o GROUP BY o.salesChannel")
    List<Object[]> countOrdersByChannel();

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
    Long countByStatus(@Param("status") OrderStatus status);

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status != 'CANCELLED'")
    BigDecimal sumTotalRevenue();


    @Query("""
        SELECT DATE(o.createdAt), SUM(o.totalAmount) 
        FROM Order o 
        WHERE o.createdAt >= :startDate 
        AND o.status != 'CANCELLED' 
        GROUP BY DATE(o.createdAt) 
        ORDER BY DATE(o.createdAt) DESC
    """)
    List<Object[]> findDailyRevenue(
            @Param("startDate") LocalDateTime startDate);

    Page<Order> findByCustomerId(UUID customerId, Pageable pageable);
}
