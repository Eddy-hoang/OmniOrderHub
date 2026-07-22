package com.intern.omniorderhub.domain.customer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRequest {
    @NotBlank(message = "TÃƒÂªn khÃƒÂ¡ch hÃƒÂ ng khÃƒÂ´ng Ã„â€˜Ã†Â°Ã¡Â»Â£c Ã„â€˜Ã¡Â»Æ’ trÃ¡Â»â€˜ng")
    private String name;

    @NotBlank(message = "SÃ¡Â»â€˜ Ã„â€˜iÃ¡Â»â€¡n thoÃ¡ÂºÂ¡i khÃƒÂ¡ch khÃƒÂ´ng Ã„â€˜Ã†Â°Ã¡Â»Â£c Ã„â€˜Ã¡Â»Æ’ trÃ¡Â»â€˜ng")
    @Size(min =10,max = 11,message = "SÃ¡Â»â€˜ Ã„â€˜iÃ¡Â»â€¡n thoÃ¡ÂºÂ¡i phÃ¡ÂºÂ£i cÃƒÂ³ tÃ¡Â»Â« 10-11 chÃ¡Â»Â© sÃ¡Â»â€˜")
    private String phone;

    private String email;
    private String address;
}
//DTO nÃƒÂ y nhÃ¡ÂºÂ­n dÃ¡Â»Â¯ liÃ¡Â»â€¡u tÃ¡Â»Â« client khi tÃ¡ÂºÂ¡o hoÃ¡ÂºÂ·c cÃ¡ÂºÂ­p nhÃ¡ÂºÂ­t khÃƒÂ¡ch hÃƒÂ ng. SÃ¡Â»Â­ dÃ¡Â»Â¥ng validation Ã„â€˜Ã¡Â»Æ’ Ã„â€˜Ã¡ÂºÂ£m bÃ¡ÂºÂ£o dÃ¡Â»Â¯ liÃ¡Â»â€¡u Ã„â€˜Ã¡ÂºÂ§u vÃƒÂ o hÃ¡Â»Â£p lÃ¡Â»â€¡.
