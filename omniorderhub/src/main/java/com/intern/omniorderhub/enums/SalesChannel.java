package com.intern.omniorderhub.enums;

public enum SalesChannel {
    WEBSITE("Website"),
    SHOPEE("Shopee"),
    FACEBOOK("Facebook"),
    TIKTOK("TikTok"),
    OTHER("Khác");

    private final String displayName;

    SalesChannel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}