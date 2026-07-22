package com.intern.omniorderhub.infrastructure.integration.shopee.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Data
@ConfigurationProperties(prefix = "shopee")
public class ShopeeProperties {
    private String partnerId;
    private String partnerKey;
    private String redirectUri;
    private String shopId;
}
