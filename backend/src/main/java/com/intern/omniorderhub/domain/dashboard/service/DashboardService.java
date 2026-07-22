package com.intern.omniorderhub.domain.dashboard.service;

import com.intern.omniorderhub.domain.dashboard.dto.DashboardResponse;
import com.intern.omniorderhub.domain.order.entity.Order;
import com.intern.omniorderhub.domain.product.entity.Product;
import com.intern.omniorderhub.domain.shared.enums.OrderStatus;
import com.intern.omniorderhub.domain.shared.enums.SalesChannel;
import com.intern.omniorderhub.domain.order.repository.OrderRepository;
import com.intern.omniorderhub.domain.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public DashboardResponse getDashboardData() {
        log.info("Ã°Å¸â€œÅ  Fetching dashboard data...");

        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        // 1. ThÃ¡Â»â€˜ng kÃƒÂª tÃ¡Â»â€¢ng quan
        DashboardResponse.Stats stats = buildStats(startOfDay);

        // 2. Ã„ÂÃ†Â¡n hÃƒÂ ng theo trÃ¡ÂºÂ¡ng thÃƒÂ¡i
        List<DashboardResponse.StatusCount> ordersByStatus = buildOrdersByStatus();

        // 3. Ã„ÂÃ†Â¡n hÃƒÂ ng theo kÃƒÂªnh
        List<DashboardResponse.ChannelCount> ordersByChannel = buildOrdersByChannel();

        // 4. 5 Ã„â€˜Ã†Â¡n hÃƒÂ ng gÃ¡ÂºÂ§n nhÃ¡ÂºÂ¥t
        List<DashboardResponse.RecentOrder> recentOrders = buildRecentOrders();

        // 5. SÃ¡ÂºÂ£n phÃ¡ÂºÂ©m sÃ¡ÂºÂ¯p hÃ¡ÂºÂ¿t hÃƒÂ ng
        List<DashboardResponse.LowStockProduct> lowStockProducts = buildLowStockProducts();

        return DashboardResponse.builder()
                .stats(stats)
                .ordersByStatus(ordersByStatus)
                .ordersByChannel(ordersByChannel)
                .recentOrders(recentOrders)
                .lowStockProducts(lowStockProducts)
                .build();
    }

    // ============================================================
    // PRIVATE METHODS
    // ============================================================

    /**
     * 1. ThÃ¡Â»â€˜ng kÃƒÂª tÃ¡Â»â€¢ng quan
     */
    private DashboardResponse.Stats buildStats(LocalDateTime startOfDay) {
        Long todayOrders = orderRepository.countOrdersFromDate(startOfDay);
        BigDecimal todayRevenue = orderRepository.sumRevenueFromDate(startOfDay);
        Long pendingOrders = orderRepository.countByStatus(OrderStatus.PENDING); // CÃ¡ÂºÂ§n thÃƒÂªm method
        Long shippingOrders = orderRepository.countByStatus(OrderStatus.SHIPPING);
        Long totalOrders = orderRepository.count();
        BigDecimal totalRevenue = orderRepository.sumTotalRevenue(); // CÃ¡ÂºÂ§n thÃƒÂªm method

        return DashboardResponse.Stats.builder()
                .todayOrders(todayOrders != null ? todayOrders : 0L)
                .todayRevenue(todayRevenue != null ? todayRevenue : BigDecimal.ZERO)
                .pendingOrders(pendingOrders != null ? pendingOrders : 0L)
                .shippingOrders(shippingOrders != null ? shippingOrders : 0L)
                .totalOrders(totalOrders != null ? totalOrders : 0L)
                .totalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                .build();
    }

    /**
     * 2. PhÃƒÂ¢n bÃ¡Â»â€˜ Ã„â€˜Ã†Â¡n theo trÃ¡ÂºÂ¡ng thÃƒÂ¡i
     */
    private List<DashboardResponse.StatusCount> buildOrdersByStatus() {
        List<Object[]> results = orderRepository.countOrdersByStatus();
        List<DashboardResponse.StatusCount> list = new ArrayList<>();

        for (Object[] row : results) {
            // Ã¢Å“â€¦ LÃ¡ÂºÂ¥y trÃ¡Â»Â±c tiÃ¡ÂºÂ¿p enum, khÃƒÂ´ng ÃƒÂ©p thÃƒÂ nh String
            OrderStatus status = (OrderStatus) row[0];
            Long count = (Long) row[1];

            list.add(DashboardResponse.StatusCount.builder()
                    .status(status.name())          // dÃƒÂ¹ng name() Ã„â€˜Ã¡Â»Æ’ lÃ¡ÂºÂ¥y tÃƒÂªn enum
                    .count(count)
                    .label(status.getDisplayName()) // Ã„â€˜ÃƒÂ£ cÃƒÂ³ getDisplayName()
                    .color(getStatusColor(status))
                    .build());
        }
        return list;
    }

    /**
     * 3. PhÃƒÂ¢n bÃ¡Â»â€˜ Ã„â€˜Ã†Â¡n theo kÃƒÂªnh
     */
    private List<DashboardResponse.ChannelCount> buildOrdersByChannel() {
        List<Object[]> results = orderRepository.countOrdersByChannel();
        List<DashboardResponse.ChannelCount> list = new ArrayList<>();

        for (Object[] row : results) {
            // LÃ¡ÂºÂ¥y trÃ¡Â»Â±c tiÃ¡ÂºÂ¿p enum, khÃƒÂ´ng ÃƒÂ©p thÃƒÂ nh String
            SalesChannel channel = (SalesChannel) row[0];
            Long count = (Long) row[1];

            list.add(DashboardResponse.ChannelCount.builder()
                    .channel(channel.name())
                    .count(count)
                    .label(channel.getDisplayName()) // Ã„â€˜ÃƒÂ£ cÃƒÂ³ getDisplayName()
                    .build());
        }
        return list;
    }

    /**
     * 4. 5 Ã„â€˜Ã†Â¡n hÃƒÂ ng gÃ¡ÂºÂ§n nhÃ¡ÂºÂ¥t
     */
    private List<DashboardResponse.RecentOrder> buildRecentOrders() {
        Pageable pageable = PageRequest.of(0, 5);
        List<Order> orders = orderRepository.findAll(pageable).getContent();

        return orders.stream().map(order -> DashboardResponse.RecentOrder.builder()
                .id(order.getId())
                .orderCode(order.getOrderCode())
                .customerName(order.getCustomer().getName())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .createdAt(order.getCreatedAt())
                .build()).collect(Collectors.toList());
    }

    /**
     * 5. SÃ¡ÂºÂ£n phÃ¡ÂºÂ©m sÃ¡ÂºÂ¯p hÃ¡ÂºÂ¿t hÃƒÂ ng (stock < 10)
     */
    private List<DashboardResponse.LowStockProduct> buildLowStockProducts() {
        List<Product> products = productRepository.findByStockQuantityLessThan(10);

        return products.stream().map(product -> DashboardResponse.LowStockProduct.builder()
                .id(product.getId())
                .name(product.getName())
                .code(product.getCode())
                .stockQuantity(product.getStockQuantity())
                .price(product.getPrice())
                .build()).collect(Collectors.toList());
    }

    /**
     * HÃƒÂ m phÃ¡Â»Â¥ trÃ¡Â»Â£: LÃ¡ÂºÂ¥y mÃƒÂ u sÃ¡ÂºÂ¯c cho trÃ¡ÂºÂ¡ng thÃƒÂ¡i
     */
    private String getStatusColor(OrderStatus status) {
        return switch (status) {
            case PENDING -> "amber";
            case CONFIRMED -> "blue";
            case PACKING -> "purple";
            case SHIPPING -> "cyan";
            case COMPLETED -> "green";
            case CANCELLED -> "red";
        };
    }
}