package com.intern.omniorderhub.domain.product.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ProductRequest {

    @NotBlank(message = "TÃƒÂªn sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m khÃƒÂ´ng Ã„â€˜Ã†Â°Ã¡Â»Â£c Ã„â€˜Ã¡Â»Æ’ trÃ¡Â»â€˜ng")
    private String name;

    @NotBlank(message = "MÃƒÂ£ sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m khÃƒÂ´ng Ã„â€˜Ã†Â°Ã¡Â»Â£c Ã„â€˜Ã¡Â»Æ’ trÃ¡Â»â€˜ng")
    private String code;

    @NotNull(message = "GiÃƒÂ¡ sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m khÃƒÂ´ng Ã„â€˜Ã†Â°Ã¡Â»Â£c Ã„â€˜Ã¡Â»Æ’ trÃ¡Â»â€˜ng")
    @Min(value = 0, message = "GiÃƒÂ¡ sÃ¡ÂºÂ£n phÃ¡ÂºÂ©m phÃ¡ÂºÂ£i >= 0")
    private BigDecimal price;

    @Min(value = 0, message = "TÃ¡Â»â€œn kho phÃ¡ÂºÂ£i >= 0")
    private Integer stockQuantity;

    private String description;
}