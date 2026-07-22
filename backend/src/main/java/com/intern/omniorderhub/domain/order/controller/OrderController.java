package com.intern.omniorderhub.domain.order.controller;

import com.intern.omniorderhub.domain.order.dto.OrderRequest;
import com.intern.omniorderhub.domain.order.dto.OrderResponse;
import com.intern.omniorderhub.domain.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;


@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    // 1. GET /api/orders - LÃ¡ÂºÂ¥y danh sÃƒÂ¡ch Ã„â€˜Ã†Â¡n hÃƒÂ ng
    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getOrders(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String channel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Getting orders: search={}, status={}, channel={}, page={}, size={}",
                search, status, channel, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<OrderResponse> orders = orderService.getOrders(search, status, channel, pageable);

        return ResponseEntity.ok(orders);
    }

    // 2. GET /api/orders/{id} - LÃ¡ÂºÂ¥y chi tiÃ¡ÂºÂ¿t Ã„â€˜Ã†Â¡n hÃƒÂ ng
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable UUID id) {
        log.info("Getting order detail: {}", id);
        OrderResponse order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }

    // 3. POST /api/orders - TÃ¡ÂºÂ¡o Ã„â€˜Ã†Â¡n hÃƒÂ ng mÃ¡Â»â€ºi
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        log.info("Creating new order...");
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 4. PUT /api/orders/{id}/status - CÃ¡ÂºÂ­p nhÃ¡ÂºÂ­t trÃ¡ÂºÂ¡ng thÃƒÂ¡i
    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable UUID id,
            @RequestParam String status) {

        log.info("Updating order status: {} -> {}", id, status);
        OrderResponse response = orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok(response);
    }

    // 5. DELETE /api/orders/{id} - XÃƒÂ³a/HÃ¡Â»Â§y Ã„â€˜Ã†Â¡n hÃƒÂ ng
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable UUID id) {
        log.info("Ã°Å¸â€”â€˜Ã¯Â¸Â Deleting order: {}", id);
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}

