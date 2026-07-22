package com.intern.omniorderhub.domain.shared.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}
