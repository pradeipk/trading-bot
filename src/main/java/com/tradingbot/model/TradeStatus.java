package com.tradingbot.model;

/**
 * Enum representing different statuses of a trade
 */
public enum TradeStatus {
    PENDING("Pending"),
    EXECUTED("Executed"),
    CANCELLED("Cancelled"),
    FAILED("Failed"),
    PARTIALLY_FILLED("Partially Filled");
    
    private final String displayName;
    
    TradeStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
} 