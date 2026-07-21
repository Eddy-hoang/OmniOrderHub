package com.intern.omniorderhub.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
@Slf4j
public class JwtTokenProvider {

    // Lấy chuỗi bí mật từ file application.properties
    @Value("${jwt.secret}")
    private String jwtSecret;

    // Lấy thời gian sống của token (ms) từ file application.properties
    @Value("${jwt.expiration}")
    private long jwtExpirationMs;

    // Đây là khóa bí mật dùng để ký và xác thực token
    private SecretKey secretKey;

    //tự chạy sau thi spring tạo bean cho jwtprovider
    @PostConstruct
    public void init() {
        byte[] keyBytes = jwtSecret.getBytes();
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        log.info("JWT Secret Key initialized successfully!");
    }

    /**
     * 🎫 Tạo JWT Token cho một username
     *
     * @param username Tên đăng nhập của user
     * @return Chuỗi JWT Token (dài, ví dụ: eyJhbGciOiJIUzUxMiJ9...)
     *
     * 🧠 GIẢI THÍCH:
     * - setSubject(username): Gán username vào token
     * - setIssuedAt(now): Ghi thời gian tạo
     * - setExpiration(expiryDate): Ghi thời gian hết hạn
     * - signWith(secretKey): Ký token để chống giả mạo
     * - compact(): Tạo ra chuỗi token hoàn chỉnh
     */
    public String generateToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        String token = Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(secretKey, SignatureAlgorithm.HS512)
                .compact();

        log.debug("🔑 Generated token for user: {}", username);
        return token;
    }

    /**
     * 🔍 Lấy username từ token
     *
     * @param token JWT Token
     * @return Username (tên đăng nhập)
     *
     * 🧠 GIẢI THÍCH:
     * Khi client gửi token lên, server cần biết token đó của ai.
     * Hàm này giải mã token, lấy ra trường "subject" (chính là username).
     */
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }

    /**
     * ✅ Kiểm tra token có hợp lệ không
     *
     * @param token JWT Token
     * @return true nếu hợp lệ, false nếu không
     *
     * 🧠 GIẢI THÍCH:
     * - parseClaimsJws(token) sẽ thử giải mã và xác thực token.
     * - Nếu token bị sửa đổi, hoặc hết hạn, hoặc chữ ký sai -> ném Exception.
     * - Bắt Exception và trả về false.
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            log.error("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }
}

