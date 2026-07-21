package com.intern.omniorderhub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter(){
        CorsConfiguration config = new CorsConfiguration();

        //cho fe gọi (react chạy 5173 va 3000)
        config.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "http://localhost:3000",
                "http://127.0.0.1:5173",
                "http://127.0.0.1:3000"
        ));

        //Cho phép các method HTTP
        config.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));

        //Cho phép tất cả headers
        config.setAllowedHeaders(List.of("*"));

        //Cho phép gửi kèm credentials (cookie, authorization header)
        config.setAllowCredentials(true);

        //Thời gian cache CORS preflight (1 giờ)
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}
