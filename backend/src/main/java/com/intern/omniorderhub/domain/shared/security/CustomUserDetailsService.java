package com.intern.omniorderhub.domain.shared.security;

import com.intern.omniorderhub.domain.auth.entity.StoreOwner;
import com.intern.omniorderhub.domain.auth.repository.StoreOwnerRepository;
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

        // ChÃ¡Â»â€° cÃƒÂ³ 1 vai trÃƒÂ² duy nhÃ¡ÂºÂ¥t lÃƒÂ  OWNER
        return User.builder()
                .username(owner.getUsername())
                .password(owner.getPassword()) // MÃ¡ÂºÂ­t khÃ¡ÂºÂ©u Ã„â€˜ÃƒÂ£ Ã„â€˜Ã†Â°Ã¡Â»Â£c BCrypt mÃƒÂ£ hÃƒÂ³a trong DB
                .roles("OWNER") // Spring Security tÃ¡Â»Â± Ã„â€˜Ã¡Â»â„¢ng thÃƒÂªm prefix "ROLE_"
                .build();
    }
}

