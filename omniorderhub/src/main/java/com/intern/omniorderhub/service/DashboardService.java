package com.intern.omniorderhub.service;

import com.intern.omniorderhub.dto.DashboardResponse;
import com.intern.omniorderhub.entity.Order;
import com.intern.omniorderhub.entity.Product;
import com.intern.omniorderhub.enums.OrderStatus;
import com.intern.omniorderhub.enums.SalesChannel;
import com.intern.omniorderhub.repository.OrderRepository;
import com.intern.omniorderhub.repository.ProductRepository;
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
        log.info("📊 Fetching dashboard data...");

        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        // 1. Thống kê tổng quan
        DashboardResponse.Stats stats = buildStats(startOfDay);

        // 2. Đơn hàng theo trạng thái
        List<DashboardResponse.StatusCount> ordersByStatus = buildOrdersByStatus();

        // 3. Đơn hàng theo kênh
        List<DashboardResponse.ChannelCount> ordersByChannel = buildOrdersByChannel();

        // 4. 5 đơn hàng gần nhất
        List<DashboardResponse.RecentOrder> recentOrders = buildRecentOrders();

        // 5. Sản phẩm sắp hết hàng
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
     * 1. Thống kê tổng quan
     */
    private DashboardResponse.Stats buildStats(LocalDateTime startOfDay) {
        Long todayOrders = orderRepository.countOrdersFromDate(startOfDay);
        BigDecimal todayRevenue = orderRepository.sumRevenueFromDate(startOfDay);
        Long pendingOrders = orderRepository.countByStatus(OrderStatus.PENDING); // Cần thêm method
        Long shippingOrders = orderRepository.countByStatus(OrderStatus.SHIPPING);
        Long totalOrders = orderRepository.count();
        BigDecimal totalRevenue = orderRepository.sumTotalRevenue(); // Cần thêm method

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
     * 2. Phân bố đơn theo trạng thái
     */
    private List<DashboardResponse.StatusCount> buildOrdersByStatus() {
        List<Object[]> results = orderRepository.countOrdersByStatus();
        List<DashboardResponse.StatusCount> list = new ArrayList<>();

        for (Object[] row : results) {
            // ✅ Lấy trực tiếp enum, không ép thành String
            OrderStatus status = (OrderStatus) row[0];
            Long count = (Long) row[1];

            list.add(DashboardResponse.StatusCount.builder()
                    .status(status.name())          // dùng name() để lấy tên enum
                    .count(count)
                    .label(status.getDisplayName()) // đã có getDisplayName()
                    .color(getStatusColor(status))
                    .build());
        }
        return list;
    }

    /**
     * 3. Phân bố đơn theo kênh
     */
    private List<DashboardResponse.ChannelCount> buildOrdersByChannel() {
        List<Object[]> results = orderRepository.countOrdersByChannel();
        List<DashboardResponse.ChannelCount> list = new ArrayList<>();

        for (Object[] row : results) {
            // Lấy trực tiếp enum, không ép thành String
            SalesChannel channel = (SalesChannel) row[0];
            Long count = (Long) row[1];

            list.add(DashboardResponse.ChannelCount.builder()
                    .channel(channel.name())
                    .count(count)
                    .label(channel.getDisplayName()) // đã có getDisplayName()
                    .build());
        }
        return list;
    }

    /**
     * 4. 5 đơn hàng gần nhất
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
     * 5. Sản phẩm sắp hết hàng (stock < 10)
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
     * Hàm phụ trợ: Lấy màu sắc cho trạng thái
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