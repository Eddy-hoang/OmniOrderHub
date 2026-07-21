package com.intern.omniorderhub.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class DashboardResponse {

    private Stats stats;
    private List<StatusCount> ordersByStatus;
    private List<ChannelCount> ordersByChannel;
    private List<RecentOrder> recentOrders;
    private List<LowStockProduct> lowStockProducts;

    // ============================================================
    // INNER CLASS: Stats (Thống kê tổng quan)
    // ============================================================
    @Data
    @Builder
    public static class Stats {
        private Long todayOrders;
        private BigDecimal todayRevenue;
        private Long pendingOrders;
        private Long shippingOrders;
        private Long totalOrders;
        private BigDecimal totalRevenue;
    }

    // ============================================================
    // INNER CLASS: StatusCount (Đếm theo trạng thái)
    // ============================================================
    @Data
    @Builder
    public static class StatusCount {
        private String status;
        private Long count;
        private String label;   // Tên hiển thị: "Chờ xác nhận", "Đã xác nhận"...
        private String color;   // Màu hiển thị: amber, blue, purple...
    }

    // INNER CLASS: ChannelCount (Đếm theo kênh)
    @Data
    @Builder
    public static class ChannelCount {
        private String channel;
        private Long count;
        private String label;
    }

    // INNER CLASS: RecentOrder (Đơn hàng gần nhất)
    @Data
    @Builder
    public static class RecentOrder {
        private UUID id;
        private String orderCode;
        private String customerName;
        private BigDecimal totalAmount;
        private String status;
        private LocalDateTime createdAt;
    }

    // ============================================================
    // INNER CLASS: LowStockProduct (Sản phẩm tồn kho thấp)
    // ============================================================
    @Data
    @Builder
    public static class LowStockProduct {
        private UUID id;
        private String name;
        private String code;
        private Integer stockQuantity;
        private BigDecimal price;
    }
}