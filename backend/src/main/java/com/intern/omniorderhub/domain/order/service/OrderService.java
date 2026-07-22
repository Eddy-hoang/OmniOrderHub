package com.intern.omniorderhub.service;

import com.intern.omniorderhub.dto.OrderRequest;
import com.intern.omniorderhub.dto.OrderResponse;
import com.intern.omniorderhub.entity.Customer;
import com.intern.omniorderhub.entity.Order;
import com.intern.omniorderhub.entity.OrderItem;
import com.intern.omniorderhub.entity.Product;
import com.intern.omniorderhub.enums.OrderStatus;
import com.intern.omniorderhub.enums.SalesChannel;
import com.intern.omniorderhub.repository.CustomerRepository;
import com.intern.omniorderhub.repository.OrderRepository;
import com.intern.omniorderhub.repository.ProductRepository;
import com.intern.omniorderhub.util.OrderCodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating new order...");

        Customer customer = getOrCreateCustomer(request.getCustomer());
        log.debug("Customer: {}", customer.getName());

        // 2. TẠO ĐƠN HÀNG
        Order order = Order.builder()
                .orderCode(OrderCodeGenerator.generate())
                .customer(customer)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PENDING)
                .salesChannel(request.getSalesChannel())
                .shippingAddress(request.getShippingAddress())
                .note(request.getNote())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderRequest.OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(UUID.fromString(itemReq.getProductId()))
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            if (product.getStockQuantity() < itemReq.getQuantity()) {
                throw new RuntimeException("Sản phẩm " + product.getName() + " không đủ hàng");
            }

            // 3c. Trừ tồn kho
            product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());
            productRepository.save(product);

            // 3d. Tạo OrderItem
            OrderItem item = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .unitPrice(product.getPrice())
                    .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())))
                    .build();

            orderItems.add(item);
            totalAmount = totalAmount.add(item.getTotalPrice());
        }

        // 4. Cập nhật tổng tiền và lưu
        order.setTotalAmount(totalAmount);
        order.setOrderItems(orderItems);

        Order savedOrder = orderRepository.save(order);
        log.info("Order created: {}", savedOrder.getOrderCode());

        return mapToResponse(savedOrder);
    }

    // 2. LẤY DANH SÁCH ĐƠN HÀNG (CÓ PHÂN TRANG)
    public Page<OrderResponse> getOrders(String search, String status, String channel, Pageable pageable) {
        log.debug("📋 Fetching orders...");

        Page<Order> orders;

        // Có tìm kiếm
        if (search != null && !search.isEmpty()) {
            orders = orderRepository.findByCustomer_NameContainingIgnoreCaseOrOrderCodeContainingIgnoreCase(
                    search, search, pageable);
        }
        // Có lọc theo trạng thái và kênh
        else if (status != null && channel != null) {
            OrderStatus orderStatus = OrderStatus.valueOf(status);
            SalesChannel salesChannel = SalesChannel.valueOf(channel);
            orders = orderRepository.findByStatusAndSalesChannel(orderStatus, salesChannel, pageable);
        }
        // Chỉ lọc theo trạng thái
        else if (status != null) {
            OrderStatus orderStatus = OrderStatus.valueOf(status);
            orders = orderRepository.findByStatus(orderStatus, pageable);
        }
        // Chỉ lọc theo kênh
        else if (channel != null) {
            SalesChannel salesChannel = SalesChannel.valueOf(channel);
            orders = orderRepository.findBySalesChannel(salesChannel, pageable);
        }
        // Không lọc, lấy tất cả
        else {
            orders = orderRepository.findAll(pageable);
        }

        return orders.map(this::mapToResponse);
    }

    // ============================================================
    // 3. LẤY CHI TIẾT ĐƠN HÀNG
    // ============================================================

    public OrderResponse getOrderById(UUID orderId) {
        log.debug("Fetching order: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        return mapToResponse(order);
    }

    // ============================================================
    // 4. CẬP NHẬT TRẠNG THÁI ĐƠN HÀNG
    // ============================================================

    @Transactional
    public OrderResponse updateOrderStatus(UUID orderId, String newStatusStr) {
        log.info("Updating order status: {} -> {}", orderId, newStatusStr);

        // 1. Tìm đơn hàng
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // 2. Chuyển đổi status
        OrderStatus newStatus = OrderStatus.valueOf(newStatusStr);

        // 3. Kiểm tra luồng trạng thái hợp lệ
        if (!isValidStatusTransition(order.getStatus(), newStatus)) {
            throw new RuntimeException("Không thể chuyển từ " + order.getStatus() + " sang " + newStatus);
        }

        // 4. Cập nhật
        order.setStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);

        log.info("Order status updated: {} -> {}", orderId, newStatus);
        return mapToResponse(updatedOrder);
    }

    // ============================================================
    // 5. XÓA/HỦY ĐƠN HÀNG
    // ============================================================

    @Transactional
    public void deleteOrder(UUID orderId) {
        log.info("🗑Deleting order: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Chỉ cho phép xóa nếu trạng thái PENDING hoặc CONFIRMED
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new RuntimeException("Không thể xóa đơn hàng đã ở trạng thái " + order.getStatus());
        }

        orderRepository.delete(order);
        log.info("Order deleted: {}", orderId);
    }

    // ============================================================
    // 6. PRIVATE METHODS - HÀM PHỤ TRỢ
    // ============================================================

    /**
     * Tìm hoặc tạo mới khách hàng
     */
    private Customer getOrCreateCustomer(OrderRequest.CustomerInfoRequest customerReq) {
        // Tìm khách hàng theo số điện thoại
        Customer existingCustomer = customerRepository.findByPhone(customerReq.getPhone());

        if (existingCustomer != null) {
            // Cập nhật thông tin nếu có thay đổi
            existingCustomer.setName(customerReq.getName());
            if (customerReq.getEmail() != null) {
                existingCustomer.setEmail(customerReq.getEmail());
            }
            if (customerReq.getAddress() != null) {
                existingCustomer.setAddress(customerReq.getAddress());
            }
            return customerRepository.save(existingCustomer);
        }

        // Tạo mới khách hàng
        Customer newCustomer = Customer.builder()
                .name(customerReq.getName())
                .phone(customerReq.getPhone())
                .email(customerReq.getEmail())
                .address(customerReq.getAddress())
                .build();

        return customerRepository.save(newCustomer);
    }

    /**
     * Kiểm tra luồng chuyển trạng thái có hợp lệ không
     */
    private boolean isValidStatusTransition(OrderStatus current, OrderStatus next) {
        // Danh sách các chuyển đổi hợp lệ
        return switch (current) {
            case PENDING -> next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED;
            case CONFIRMED -> next == OrderStatus.PACKING || next == OrderStatus.CANCELLED;
            case PACKING -> next == OrderStatus.SHIPPING;
            case SHIPPING -> next == OrderStatus.COMPLETED;
            default -> false;
        };
    }

    /**
     * Chuyển đổi Entity thành Response DTO
     */
    private OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderCode(order.getOrderCode())
                .customer(OrderResponse.CustomerResponse.builder()
                        .id(order.getCustomer().getId())
                        .name(order.getCustomer().getName())
                        .phone(order.getCustomer().getPhone())
                        .email(order.getCustomer().getEmail())
                        .address(order.getCustomer().getAddress())
                        .build())
                .orderDate(order.getOrderDate())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .salesChannel(order.getSalesChannel())
                .shippingAddress(order.getShippingAddress())
                .note(order.getNote())
                .items(order.getOrderItems().stream()
                        .map(item -> OrderResponse.OrderItemResponse.builder()
                                .id(item.getId())
                                .product(OrderResponse.ProductResponse.builder()
                                        .id(item.getProduct().getId())
                                        .name(item.getProduct().getName())
                                        .code(item.getProduct().getCode())
                                        .price(item.getProduct().getPrice())
                                        .build())
                                .quantity(item.getQuantity())
                                .unitPrice(item.getUnitPrice())
                                .totalPrice(item.getTotalPrice())
                                .build())
                        .collect(Collectors.toList()))
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
