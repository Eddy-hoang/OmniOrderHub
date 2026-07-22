package com.intern.omniorderhub.domain.order.dto;

import com.intern.omniorderhub.domain.shared.enums.SalesChannel;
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

    @NotNull(message = "ThÃƒÂ´ng tin khÃƒÂ¡ch hÃƒÂ ng khÃƒÂ´ng Ã„â€˜Ã†Â°Ã¡Â»Â£c Ã„â€˜Ã¡Â»Æ’ trÃ¡Â»â€˜ng")
    @Valid
    private CustomerInfoRequest customer;

    @NotNull(message = "Danh sÃƒÂ¡ch sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m khÃƒÂ´ng Ã„â€˜Ã†Â°Ã¡Â»Â£c Ã„â€˜Ã¡Â»Æ’ trÃ¡Â»â€˜ng")
    @Size(min = 1, message = "PhÃ¡ÂºÂ£i cÃƒÂ³ ÃƒÂ­t nhÃ¡ÂºÂ¥t 1 sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m")
    @Valid
    private List<OrderItemRequest> items;

    @NotBlank(message = "Ã„ÂÃ¡Â»â€¹a chÃ¡Â»â€° giao hÃƒÂ ng khÃƒÂ´ng Ã„â€˜Ã†Â°Ã¡Â»Â£c Ã„â€˜Ã¡Â»Æ’ trÃ¡Â»â€˜ng")
    private String shippingAddress;

    private String note;

    @NotNull(message = "KÃƒÂªnh bÃƒÂ¡n hÃƒÂ ng khÃƒÂ´ng Ã„â€˜Ã†Â°Ã¡Â»Â£c Ã„â€˜Ã¡Â»Æ’ trÃ¡Â»â€˜ng")
    private SalesChannel salesChannel;

    // ============================================================
    // INNER CLASS: CustomerInfoRequest
    // ============================================================
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerInfoRequest {
        @NotBlank(message = "TÃƒÂªn khÃƒÂ¡ch hÃƒÂ ng khÃƒÂ´ng Ã„â€˜Ã†Â°Ã¡Â»Â£c Ã„â€˜Ã¡Â»Æ’ trÃ¡Â»â€˜ng")
        private String name;

        @NotBlank(message = "SÃ¡Â»â€˜ Ã„â€˜iÃ¡Â»â€¡n thoÃ¡ÂºÂ¡i khÃƒÂ´ng Ã„â€˜Ã†Â°Ã¡Â»Â£c Ã„â€˜Ã¡Â»Æ’ trÃ¡Â»â€˜ng")
        @Size(min = 10, max = 11, message = "SÃ¡Â»â€˜ Ã„â€˜iÃ¡Â»â€¡n thoÃ¡ÂºÂ¡i phÃ¡ÂºÂ£i cÃƒÂ³ 10-11 chÃ¡Â»Â¯ sÃ¡Â»â€˜")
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
        @NotNull(message = "ID sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m khÃƒÂ´ng Ã„â€˜Ã†Â°Ã¡Â»Â£c Ã„â€˜Ã¡Â»Æ’ trÃ¡Â»â€˜ng")
        private String productId;  // UUID dÃ¡ÂºÂ¡ng String

        @NotNull(message = "SÃ¡Â»â€˜ lÃ†Â°Ã¡Â»Â£ng khÃƒÂ´ng Ã„â€˜Ã†Â°Ã¡Â»Â£c Ã„â€˜Ã¡Â»Æ’ trÃ¡Â»â€˜ng")
        private Integer quantity;
    }
}
