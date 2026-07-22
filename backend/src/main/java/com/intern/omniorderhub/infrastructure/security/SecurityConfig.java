package com.intern.omniorderhub.infrastructure.security;

import com.intern.omniorderhub.domain.shared.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. CORS - Cho phÃƒÂ©p Frontend gÃ¡Â»Âi API (nÃ¡ÂºÂ¿u dÃƒÂ¹ng CorsConfig riÃƒÂªng)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // 2. TÃ¡ÂºÂ¯t CSRF - VÃƒÂ¬ API stateless, khÃƒÂ´ng lÃ†Â°u session
                .csrf(csrf -> csrf.disable())

                // 3. KhÃƒÂ´ng lÃ†Â°u session (Stateless)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 4. PhÃƒÂ¢n quyÃ¡Â»Ân
                .authorizeHttpRequests(auth -> auth
                        // API /auth/login Ã„â€˜Ã†Â°Ã¡Â»Â£c phÃƒÂ©p truy cÃ¡ÂºÂ­p khÃƒÂ´ng cÃ¡ÂºÂ§n token
                        .requestMatchers("/auth/login").permitAll()
                        // TÃ¡ÂºÂ¥t cÃ¡ÂºÂ£ API cÃƒÂ²n lÃ¡ÂºÂ¡i (vÃƒÂ­ dÃ¡Â»Â¥ /orders, /products) phÃ¡ÂºÂ£i cÃƒÂ³ token
                        .anyRequest().authenticated()
                )

                // 5. Ã„ÂÃ„Æ’ng kÃƒÂ½ JwtAuthenticationFilter TRÃ†Â¯Ã¡Â»Å¡C filter mÃ¡ÂºÂ·c Ã„â€˜Ã¡Â»â€¹nh cÃ¡Â»Â§a Spring
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }


    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "http://localhost:5173",  // Vite (React)
                "http://localhost:3000"   // Create React App
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L); // Cache preflight trong 1 giÃ¡Â»Â

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }


    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

