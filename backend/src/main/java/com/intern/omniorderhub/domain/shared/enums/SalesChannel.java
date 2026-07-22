package com.intern.omniorderhub.domain.shared.enums;

public enum SalesChannel {
    WEBSITE("Website"),
    SHOPEE("Shopee"),
    FACEBOOK("Facebook"),
    TIKTOK("TikTok"),
    OTHER("KhÃƒÂ¡c");

    private final String displayName;

    SalesChannel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}