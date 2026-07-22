package com.intern.omniorderhub.domain.auth.controller;

import com.intern.omniorderhub.domain.shared.dto.LoginRequest;
import com.intern.omniorderhub.domain.shared.dto.LoginResponse;
import com.intern.omniorderhub.domain.auth.entity.StoreOwner;
import com.intern.omniorderhub.domain.auth.repository.StoreOwnerRepository;
import com.intern.omniorderhub.domain.shared.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final StoreOwnerRepository storeOwnerRepository;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());

        // 1. XÃƒÂ¡c thÃ¡Â»Â±c username vÃƒÂ  password
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        // 2. Ã„ÂÃ¡ÂºÂ·t authentication vÃƒÂ o SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 3. TÃ¡ÂºÂ¡o JWT token
        String token = tokenProvider.generateToken(request.getUsername());

        // 4. LÃ¡ÂºÂ¥y thÃƒÂ´ng tin user tÃ¡Â»Â« database
        StoreOwner owner = storeOwnerRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 5. XÃƒÂ¢y dÃ¡Â»Â±ng response
        LoginResponse response = LoginResponse.builder()
                .token(token)
                .username(owner.getUsername())
                .fullName(owner.getFullName())
                .email(owner.getEmail())
                .phone(owner.getPhone())
                .storeName(owner.getStoreName())
                .build();

        log.info("Login successful for user: {}", request.getUsername());
        return ResponseEntity.ok(response);
    }
}

