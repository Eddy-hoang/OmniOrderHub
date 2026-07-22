package com.intern.omniorderhub.infrastructure.integration.shopee.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShopeeApiClient {
    private final ObjectMapper objectMapper;

    public JsonNode getOrders(String status, int pageSize) {
        log.info("Fetching Shopee orders with status: {}, pageSize: {}", status, pageSize);
        ObjectNode root = objectMapper.createObjectNode();
        ObjectNode data = root.putObject("data");
        data.putArray("orders"); // empty array
        return root;
    }

    public JsonNode getOrderDetail(String orderSn) {
        log.info("Fetching Shopee order detail for orderSn: {}", orderSn);
        ObjectNode order = objectMapper.createObjectNode();
        order.put("order_sn", orderSn);
        order.put("buyer_username", "mock_buyer");
        order.put("total_amount", 150.0);
        order.putArray("item_list");
        return order;
    }
}
