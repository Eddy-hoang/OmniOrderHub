package com.intern.omniorderhub.domain.shared.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
    private String token;
    private String username;
    private String fullName;
    private String email;
    private String phone;
    private String storeName;
}
