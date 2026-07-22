package com.intern.omniorderhub.domain.dashboard.dto;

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
    // INNER CLASS: Stats (ThÃ¡Â»â€˜ng kÃƒÂª tÃ¡Â»â€¢ng quan)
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
    // INNER CLASS: StatusCount (Ã„ÂÃ¡ÂºÂ¿m theo trÃ¡ÂºÂ¡ng thÃƒÂ¡i)
    // ============================================================
    @Data
    @Builder
    public static class StatusCount {
        private String status;
        private Long count;
        private String label;   // TÃƒÂªn hiÃ¡Â»Æ’n thÃ¡Â»â€¹: "ChÃ¡Â»Â xÃƒÂ¡c nhÃ¡ÂºÂ­n", "Ã„ÂÃƒÂ£ xÃƒÂ¡c nhÃ¡ÂºÂ­n"...
        private String color;   // MÃƒÂ u hiÃ¡Â»Æ’n thÃ¡Â»â€¹: amber, blue, purple...
    }

    // INNER CLASS: ChannelCount (Ã„ÂÃ¡ÂºÂ¿m theo kÃƒÂªnh)
    @Data
    @Builder
    public static class ChannelCount {
        private String channel;
        private Long count;
        private String label;
    }

    // INNER CLASS: RecentOrder (Ã„ÂÃ†Â¡n hÃƒÂ ng gÃ¡ÂºÂ§n nhÃ¡ÂºÂ¥t)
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
    // INNER CLASS: LowStockProduct (SÃ¡ÂºÂ£n phÃ¡ÂºÂ©m tÃ¡Â»â€œn kho thÃ¡ÂºÂ¥p)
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