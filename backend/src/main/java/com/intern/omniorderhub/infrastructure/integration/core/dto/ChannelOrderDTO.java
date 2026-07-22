package com.intern.omniorderhub.infrastructure.integration.core.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChannelOrderDTO {
    private String channelOrderId;
    private String channel;
    private String customerName;
    private BigDecimal totalAmount;
    private List<ChannelOrderItemDTO> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChannelOrderItemDTO {
        private String productCode;
        private String productName;
        private Integer quantity;
        private BigDecimal unitPrice;
    }
}
