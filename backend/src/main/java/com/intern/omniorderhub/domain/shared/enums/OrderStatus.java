package com.intern.omniorderhub.domain.shared.enums;

public enum OrderStatus {
    PENDING("ChÃ¡Â»Â xÃƒÂ¡c nhÃ¡ÂºÂ­n"),
    CONFIRMED("Ã„ÂÃƒÂ£ xÃƒÂ¡c nhÃ¡ÂºÂ­n"),
    PACKING("Ã„Âang Ã„â€˜ÃƒÂ³ng gÃƒÂ³i"),
    SHIPPING("Ã„Âang giao hÃƒÂ ng"),
    COMPLETED("HoÃƒÂ n thÃƒÂ nh"),
    CANCELLED("Ã„ÂÃƒÂ£ hÃ¡Â»Â§y");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}