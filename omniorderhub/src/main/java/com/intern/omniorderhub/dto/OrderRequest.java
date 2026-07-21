package com.intern.omniorderhub.dto;

import com.intern.omniorderhub.enums.SalesChannel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {

    @NotNull(message = "Thông tin khách hàng không được để trống")
    @Valid
    private CustomerInfoRequest customer;

    @NotNull(message = "Danh sách sản phẩm không được để trống")
    @Size(min = 1, message = "Phải có ít nhất 1 sản phẩm")
    @Valid
    private List<OrderItemRequest> items;

    @NotBlank(message = "Địa chỉ giao hàng không được để trống")
    private String shippingAddress;

    private String note;

    @NotNull(message = "Kênh bán hàng không được để trống")
    private SalesChannel salesChannel;

    // ============================================================
    // INNER CLASS: CustomerInfoRequest
    // ============================================================
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerInfoRequest {
        @NotBlank(message = "Tên khách hàng không được để trống")
        private String name;

        @NotBlank(message = "Số điện thoại không được để trống")
        @Size(min = 10, max = 11, message = "Số điện thoại phải có 10-11 chữ số")
        private String phone;

        private String email;

        private String address;
    }

    // ============================================================
    // INNER CLASS: OrderItemRequest
    // ============================================================
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemRequest {
        @NotNull(message = "ID sản phẩm không được để trống")
        private String productId;  // UUID dạng String

        @NotNull(message = "Số lượng không được để trống")
        private Integer quantity;
    }
}
