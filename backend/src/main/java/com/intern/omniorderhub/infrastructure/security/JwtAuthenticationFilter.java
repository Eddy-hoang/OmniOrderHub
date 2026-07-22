package com.intern.omniorderhub.infrastructure.security;

import com.intern.omniorderhub.domain.shared.security.JwtTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        try {
            // 1. LÃ¡ÂºÂ¥y token tÃ¡Â»Â« header Authorization
            String token = getTokenFromRequest(request);

            // 2. NÃ¡ÂºÂ¿u cÃƒÂ³ token vÃƒÂ  hÃ¡Â»Â£p lÃ¡Â»â€¡
            if (token != null && tokenProvider.validateToken(token)) {
                // 3. LÃ¡ÂºÂ¥y username tÃ¡Â»Â« token
                String username = tokenProvider.getUsernameFromToken(token);

                // 4. TÃ¡ÂºÂ£i thÃƒÂ´ng tin user
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // 5. TÃ¡ÂºÂ¡o authentication object
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 6. Ã„ÂÃ¡ÂºÂ·t authentication vÃƒÂ o SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authentication);

                log.debug("Authenticated user: {}", username);
            }
        } catch (Exception e) {
            log.error("Cannot set user authentication: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    /**
     * LÃ¡ÂºÂ¥y JWT token tÃ¡Â»Â« header Authorization
     * Format: "Bearer <token>"
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
