package com.intern.omniorderhub.domain.customer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerResponse {
    private UUID id;
    private String name;
    private String phone;
    private String email;
    private String address;
    private LocalDateTime createdAt;
}
//DTO trÃ¡ÂºÂ£ vÃ¡Â»Â client, bao gÃ¡Â»â€œm id vÃƒÂ  thÃ¡Â»Âi gian tÃ¡ÂºÂ¡o.
