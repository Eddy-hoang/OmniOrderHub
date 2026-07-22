package com.intern.omniorderhub.infrastructure.integration.shopee.service;

import com.intern.omniorderhub.infrastructure.integration.shopee.config.ShopeeProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Base64;

@Service
@Slf4j
public class ShopeeAuthService {
    private final ShopeeProperties properties;
    private String accessToken;
    private String refreshToken;
    private String shopId;

    public ShopeeAuthService(ShopeeProperties properties) {
        this.properties = properties;
    }

    public String getAuthorizationUrl() {
        return String.format(
                "https://partner.shopeemobile.com/api/v2/oauth/authorize?partner_id=%s&redirect=%s",
                properties.getPartnerId(), properties.getRedirectUri()
        );
    }

    public void handleCallback(String code, String shopId) {
        this.shopId = shopId;
        this.accessToken = "mock_access_token"; // thực tế parse từ response
    }

    public String generateSignature(String path, String body, long timestamp) {
        try {
            String stringToSign = properties.getPartnerId() + path + timestamp + body;
            javax.crypto.Mac sha256_HMAC = javax.crypto.Mac.getInstance("HmacSHA256");
            javax.crypto.spec.SecretKeySpec secret_key = new javax.crypto.spec.SecretKeySpec(
                    properties.getPartnerKey().getBytes(java.nio.charset.StandardCharsets.UTF_8), 
                    "HmacSHA256"
            );
            sha256_HMAC.init(secret_key);
            byte[] bytes = sha256_HMAC.doFinal(stringToSign.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate signature", e);
        }
    }

    public String getAccessToken() {
        return accessToken;
    }
}

