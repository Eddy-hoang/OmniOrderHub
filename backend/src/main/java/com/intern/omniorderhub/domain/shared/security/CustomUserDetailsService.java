package com.intern.omniorderhub.security;

import com.intern.omniorderhub.entity.StoreOwner;
import com.intern.omniorderhub.repository.StoreOwnerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final StoreOwnerRepository storeOwnerRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user from database: {}", username);

        StoreOwner owner = storeOwnerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.error("User not found: {}", username);
                    return new UsernameNotFoundException("User not found: " + username);
                });

        log.debug("User found: {}", owner.getUsername());

        // Chỉ có 1 vai trò duy nhất là OWNER
        return User.builder()
                .username(owner.getUsername())
                .password(owner.getPassword()) // Mật khẩu đã được BCrypt mã hóa trong DB
                .roles("OWNER") // Spring Security tự động thêm prefix "ROLE_"
                .build();
    }
}

