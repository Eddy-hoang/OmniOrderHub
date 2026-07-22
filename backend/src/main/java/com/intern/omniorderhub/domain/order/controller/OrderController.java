package com.intern.omniorderhub.controller;

import com.intern.omniorderhub.dto.OrderRequest;
import com.intern.omniorderhub.dto.OrderResponse;
import com.intern.omniorderhub.service.OrderService;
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

    // 1. GET /api/orders - Lấy danh sách đơn hàng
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

    // 2. GET /api/orders/{id} - Lấy chi tiết đơn hàng
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable UUID id) {
        log.info("Getting order detail: {}", id);
        OrderResponse order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }

    // 3. POST /api/orders - Tạo đơn hàng mới
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        log.info("Creating new order...");
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 4. PUT /api/orders/{id}/status - Cập nhật trạng thái
    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable UUID id,
            @RequestParam String status) {

        log.info("Updating order status: {} -> {}", id, status);
        OrderResponse response = orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok(response);
    }

    // 5. DELETE /api/orders/{id} - Xóa/Hủy đơn hàng
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable UUID id) {
        log.info("🗑️ Deleting order: {}", id);
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}

