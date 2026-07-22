package com.intern.omniorderhub.domain.order.service;

import com.intern.omniorderhub.domain.order.dto.OrderRequest;
import com.intern.omniorderhub.domain.order.dto.OrderResponse;
import com.intern.omniorderhub.infrastructure.integration.core.dto.ChannelOrderDTO;
import com.intern.omniorderhub.domain.customer.entity.Customer;
import com.intern.omniorderhub.domain.order.entity.Order;
import com.intern.omniorderhub.domain.order.entity.OrderItem;
import com.intern.omniorderhub.domain.product.entity.Product;
import com.intern.omniorderhub.domain.shared.enums.OrderStatus;
import com.intern.omniorderhub.domain.shared.enums.SalesChannel;
import com.intern.omniorderhub.domain.customer.repository.CustomerRepository;
import com.intern.omniorderhub.domain.order.repository.OrderRepository;
import com.intern.omniorderhub.domain.product.repository.ProductRepository;
import com.intern.omniorderhub.domain.shared.util.OrderCodeGenerator;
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
    public void createOrderFromChannel(ChannelOrderDTO dto) {
        log.info("Creating order from channel sync: {} ({})", dto.getChannelOrderId(), dto.getChannel());

        // 1. Check if order already exists
        if (orderRepository.findByOrderCode(dto.getChannelOrderId()) != null) {
            log.info("Order with code {} already exists. Skipping sync.", dto.getChannelOrderId());
            return;
        }

        // 2. Get or create Customer
        Customer customer = customerRepository.findAll().stream()
                .filter(c -> c.getName().equalsIgnoreCase(dto.getCustomerName()))
                .findFirst()
                .orElse(null);
        if (customer == null) {
            customer = Customer.builder()
                    .name(dto.getCustomerName())
                    .phone("CHANNEL_" + System.currentTimeMillis()) // unique mock phone
                    .address("Sync from " + dto.getChannel())
                    .build();
            customer = customerRepository.save(customer);
        }

        // 3. Create the Order
        Order order = Order.builder()
                .orderCode(dto.getChannelOrderId())
                .customer(customer)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PENDING)
                .salesChannel(SalesChannel.valueOf(dto.getChannel()))
                .shippingAddress("Channel Shipping Address")
                .note("Synced from " + dto.getChannel())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        if (dto.getItems() != null) {
            for (ChannelOrderDTO.ChannelOrderItemDTO itemDto : dto.getItems()) {
                String productCode = itemDto.getProductCode();
                if (productCode == null || productCode.isEmpty()) {
                    productCode = "UNKNOWN";
                }
                
                final String finalProductCode = productCode;
                Product product = productRepository.findByCode(finalProductCode)
                        .orElseGet(() -> {
                            Product newProd = Product.builder()
                                    .code(finalProductCode)
                                    .name(itemDto.getProductName() != null ? itemDto.getProductName() : "Product " + finalProductCode)
                                    .price(itemDto.getUnitPrice() != null ? itemDto.getUnitPrice() : BigDecimal.ZERO)
                                    .stockQuantity(100)
                                    .build();
                            return productRepository.save(newProd);
                        });

                // Deduct stock if sufficient
                int qty = itemDto.getQuantity() != null ? itemDto.getQuantity() : 1;
                if (product.getStockQuantity() >= qty) {
                    product.setStockQuantity(product.getStockQuantity() - qty);
                    productRepository.save(product);
                }

                OrderItem item = OrderItem.builder()
                        .order(order)
                        .product(product)
                        .quantity(qty)
                        .unitPrice(itemDto.getUnitPrice() != null ? itemDto.getUnitPrice() : product.getPrice())
                        .totalPrice((itemDto.getUnitPrice() != null ? itemDto.getUnitPrice() : product.getPrice())
                                .multiply(BigDecimal.valueOf(qty)))
                        .build();

                orderItems.add(item);
                totalAmount = totalAmount.add(item.getTotalPrice());
            }
        }

        order.setTotalAmount(dto.getTotalAmount() != null ? dto.getTotalAmount() : totalAmount);
        order.setOrderItems(orderItems);

        Order savedOrder = orderRepository.save(order);
        log.info("Order synced and created successfully: {}", savedOrder.getOrderCode());
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating new order...");

        Customer customer = getOrCreateCustomer(request.getCustomer());
        log.debug("Customer: {}", customer.getName());

        // 2. TÃ¡ÂºÂ O Ã„ÂÃ†Â N HÃƒâ‚¬NG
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
                throw new RuntimeException("SÃ¡ÂºÂ£n phÃ¡ÂºÂ©m " + product.getName() + " khÃƒÂ´ng Ã„â€˜Ã¡Â»Â§ hÃƒÂ ng");
            }

            // 3c. TrÃ¡Â»Â« tÃ¡Â»â€œn kho
            product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());
            productRepository.save(product);

            // 3d. TÃ¡ÂºÂ¡o OrderItem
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

        // 4. CÃ¡ÂºÂ­p nhÃ¡ÂºÂ­t tÃ¡Â»â€¢ng tiÃ¡Â»Ân vÃƒÂ  lÃ†Â°u
        order.setTotalAmount(totalAmount);
        order.setOrderItems(orderItems);

        Order savedOrder = orderRepository.save(order);
        log.info("Order created: {}", savedOrder.getOrderCode());

        return mapToResponse(savedOrder);
    }

    // 2. LÃ¡ÂºÂ¤Y DANH SÃƒÂCH Ã„ÂÃ†Â N HÃƒâ‚¬NG (CÃƒâ€œ PHÃƒâ€šN TRANG)
    public Page<OrderResponse> getOrders(String search, String status, String channel, Pageable pageable) {
        log.debug("Ã°Å¸â€œâ€¹ Fetching orders...");

        Page<Order> orders;

        // CÃƒÂ³ tÃƒÂ¬m kiÃ¡ÂºÂ¿m
        if (search != null && !search.isEmpty()) {
            orders = orderRepository.findByCustomer_NameContainingIgnoreCaseOrOrderCodeContainingIgnoreCase(
                    search, search, pageable);
        }
        // CÃƒÂ³ lÃ¡Â»Âc theo trÃ¡ÂºÂ¡ng thÃƒÂ¡i vÃƒÂ  kÃƒÂªnh
        else if (status != null && channel != null) {
            OrderStatus orderStatus = OrderStatus.valueOf(status);
            SalesChannel salesChannel = SalesChannel.valueOf(channel);
            orders = orderRepository.findByStatusAndSalesChannel(orderStatus, salesChannel, pageable);
        }
        // ChÃ¡Â»â€° lÃ¡Â»Âc theo trÃ¡ÂºÂ¡ng thÃƒÂ¡i
        else if (status != null) {
            OrderStatus orderStatus = OrderStatus.valueOf(status);
            orders = orderRepository.findByStatus(orderStatus, pageable);
        }
        // ChÃ¡Â»â€° lÃ¡Â»Âc theo kÃƒÂªnh
        else if (channel != null) {
            SalesChannel salesChannel = SalesChannel.valueOf(channel);
            orders = orderRepository.findBySalesChannel(salesChannel, pageable);
        }
        // KhÃƒÂ´ng lÃ¡Â»Âc, lÃ¡ÂºÂ¥y tÃ¡ÂºÂ¥t cÃ¡ÂºÂ£
        else {
            orders = orderRepository.findAll(pageable);
        }

        return orders.map(this::mapToResponse);
    }

    // ============================================================
    // 3. LÃ¡ÂºÂ¤Y CHI TIÃ¡ÂºÂ¾T Ã„ÂÃ†Â N HÃƒâ‚¬NG
    // ============================================================

    public OrderResponse getOrderById(UUID orderId) {
        log.debug("Fetching order: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        return mapToResponse(order);
    }

    // ============================================================
    // 4. CÃ¡ÂºÂ¬P NHÃ¡ÂºÂ¬T TRÃ¡ÂºÂ NG THÃƒÂI Ã„ÂÃ†Â N HÃƒâ‚¬NG
    // ============================================================

    @Transactional
    public OrderResponse updateOrderStatus(UUID orderId, String newStatusStr) {
        log.info("Updating order status: {} -> {}", orderId, newStatusStr);

        // 1. TÃƒÂ¬m Ã„â€˜Ã†Â¡n hÃƒÂ ng
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // 2. ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i status
        OrderStatus newStatus = OrderStatus.valueOf(newStatusStr);

        // 3. KiÃ¡Â»Æ’m tra luÃ¡Â»â€œng trÃ¡ÂºÂ¡ng thÃƒÂ¡i hÃ¡Â»Â£p lÃ¡Â»â€¡
        if (!isValidStatusTransition(order.getStatus(), newStatus)) {
            throw new RuntimeException("KhÃƒÂ´ng thÃ¡Â»Æ’ chuyÃ¡Â»Æ’n tÃ¡Â»Â« " + order.getStatus() + " sang " + newStatus);
        }

        // 4. CÃ¡ÂºÂ­p nhÃ¡ÂºÂ­t
        order.setStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);

        log.info("Order status updated: {} -> {}", orderId, newStatus);
        return mapToResponse(updatedOrder);
    }

    // ============================================================
    // 5. XÃƒâ€œA/HÃ¡Â»Â¦Y Ã„ÂÃ†Â N HÃƒâ‚¬NG
    // ============================================================

    @Transactional
    public void deleteOrder(UUID orderId) {
        log.info("Ã°Å¸â€”â€˜Deleting order: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // ChÃ¡Â»â€° cho phÃƒÂ©p xÃƒÂ³a nÃ¡ÂºÂ¿u trÃ¡ÂºÂ¡ng thÃƒÂ¡i PENDING hoÃ¡ÂºÂ·c CONFIRMED
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new RuntimeException("KhÃƒÂ´ng thÃ¡Â»Æ’ xÃƒÂ³a Ã„â€˜Ã†Â¡n hÃƒÂ ng Ã„â€˜ÃƒÂ£ Ã¡Â»Å¸ trÃ¡ÂºÂ¡ng thÃƒÂ¡i " + order.getStatus());
        }

        orderRepository.delete(order);
        log.info("Order deleted: {}", orderId);
    }

    // ============================================================
    // 6. PRIVATE METHODS - HÃƒâ‚¬M PHÃ¡Â»Â¤ TRÃ¡Â»Â¢
    // ============================================================

    /**
     * TÃƒÂ¬m hoÃ¡ÂºÂ·c tÃ¡ÂºÂ¡o mÃ¡Â»â€ºi khÃƒÂ¡ch hÃƒÂ ng
     */
    private Customer getOrCreateCustomer(OrderRequest.CustomerInfoRequest customerReq) {
        // TÃƒÂ¬m khÃƒÂ¡ch hÃƒÂ ng theo sÃ¡Â»â€˜ Ã„â€˜iÃ¡Â»â€¡n thoÃ¡ÂºÂ¡i
        Customer existingCustomer = customerRepository.findByPhone(customerReq.getPhone());

        if (existingCustomer != null) {
            // CÃ¡ÂºÂ­p nhÃ¡ÂºÂ­t thÃƒÂ´ng tin nÃ¡ÂºÂ¿u cÃƒÂ³ thay Ã„â€˜Ã¡Â»â€¢i
            existingCustomer.setName(customerReq.getName());
            if (customerReq.getEmail() != null) {
                existingCustomer.setEmail(customerReq.getEmail());
            }
            if (customerReq.getAddress() != null) {
                existingCustomer.setAddress(customerReq.getAddress());
            }
            return customerRepository.save(existingCustomer);
        }

        // TÃ¡ÂºÂ¡o mÃ¡Â»â€ºi khÃƒÂ¡ch hÃƒÂ ng
        Customer newCustomer = Customer.builder()
                .name(customerReq.getName())
                .phone(customerReq.getPhone())
                .email(customerReq.getEmail())
                .address(customerReq.getAddress())
                .build();

        return customerRepository.save(newCustomer);
    }

    /**
     * KiÃ¡Â»Æ’m tra luÃ¡Â»â€œng chuyÃ¡Â»Æ’n trÃ¡ÂºÂ¡ng thÃƒÂ¡i cÃƒÂ³ hÃ¡Â»Â£p lÃ¡Â»â€¡ khÃƒÂ´ng
     */
    private boolean isValidStatusTransition(OrderStatus current, OrderStatus next) {
        // Danh sÃƒÂ¡ch cÃƒÂ¡c chuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i hÃ¡Â»Â£p lÃ¡Â»â€¡
        return switch (current) {
            case PENDING -> next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED;
            case CONFIRMED -> next == OrderStatus.PACKING || next == OrderStatus.CANCELLED;
            case PACKING -> next == OrderStatus.SHIPPING;
            case SHIPPING -> next == OrderStatus.COMPLETED;
            default -> false;
        };
    }

    /**
     * ChuyÃ¡Â»Æ’n Ã„â€˜Ã¡Â»â€¢i Entity thÃƒÂ nh Response DTO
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
