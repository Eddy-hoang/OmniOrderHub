package com.intern.omniorderhub.infrastructure.integration.core.controller;

import com.intern.omniorderhub.infrastructure.integration.core.service.ChannelSyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;

@RestController
@RequestMapping("/webhooks")
@Slf4j
public class WebhookController {
    private final ChannelSyncService syncService;

    public WebhookController(ChannelSyncService syncService) {
        this.syncService = syncService;
    }

    @PostMapping("/shopee")
    public ResponseEntity<String> handleShopeeWebhook(@RequestBody Map<String, Object> payload) {
        String orderSn = (String) payload.get("order_sn");
        log.info("Shopee webhook: new order {}", orderSn);
        // Có thể trigger sync ngay đơn đó
        syncService.syncShopeeOrderBySn(orderSn);
        return ResponseEntity.ok("OK");
    }
}

