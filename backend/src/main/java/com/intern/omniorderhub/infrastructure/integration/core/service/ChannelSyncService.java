package com.intern.omniorderhub.infrastructure.integration.core.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.intern.omniorderhub.domain.order.service.OrderService;
import com.intern.omniorderhub.infrastructure.integration.core.dto.ChannelOrderDTO;
import com.intern.omniorderhub.infrastructure.integration.shopee.service.ShopeeApiClient;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChannelSyncService {
    private final ShopeeApiClient shopeeApiClient;
    private final OrderService orderService;

    @Transactional
    public void syncShopeeOrders() {
        JsonNode response = shopeeApiClient.getOrders("PENDING", 50);
        if (response != null && response.has("data") && response.path("data").has("orders")) {
            for (JsonNode orderNode : response.path("data").path("orders")) {
                ChannelOrderDTO dto = convertShopeeOrder(orderNode);
                orderService.createOrderFromChannel(dto);
            }
        }
    }

    @Transactional
    public void syncShopeeOrderBySn(String orderSn) {
        log.info("Syncing Shopee order by SN: {}", orderSn);
        JsonNode orderNode = shopeeApiClient.getOrderDetail(orderSn);
        if (orderNode != null) {
            ChannelOrderDTO dto = convertShopeeOrder(orderNode);
            orderService.createOrderFromChannel(dto);
        }
    }

    private ChannelOrderDTO convertShopeeOrder(JsonNode node) {
        return ChannelOrderDTO.builder()
                .channelOrderId(node.get("order_sn").asText())
                .channel("SHOPEE")
                .customerName(node.path("buyer_username").asText())
                .totalAmount(BigDecimal.valueOf(node.path("total_amount").asDouble(0.0)))
                .items(parseItems(node.path("item_list")))
                .build();
    }

    private List<ChannelOrderDTO.ChannelOrderItemDTO> parseItems(JsonNode itemListNode) {
        List<ChannelOrderDTO.ChannelOrderItemDTO> items = new ArrayList<>();
        if (itemListNode.isArray()) {
            for (JsonNode itemNode : itemListNode) {
                items.add(ChannelOrderDTO.ChannelOrderItemDTO.builder()
                        .productCode(itemNode.path("item_sku").asText())
                        .productName(itemNode.path("item_name").asText())
                        .quantity(itemNode.path("model_quantity_purchased").asInt(1))
                        .unitPrice(BigDecimal.valueOf(itemNode.path("model_original_price").asDouble(0.0)))
                        .build());
            }
        }
        return items;
    }
}
