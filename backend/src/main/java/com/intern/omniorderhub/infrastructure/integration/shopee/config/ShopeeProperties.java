package com.intern.omniorderhub.infrastructure.integration.shopee.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "shopee")
public class ShopeeProperties {
}
