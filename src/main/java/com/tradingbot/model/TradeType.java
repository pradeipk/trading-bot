package com.tradingbot.model;

/**
 * Enum representing different types of trades
 */
public enum TradeType {
    BUY("Buy"),
    SELL("Sell"),
    BUY_LIMIT("Buy Limit"),
    SELL_LIMIT("Sell Limit"),
    BUY_STOP("Buy Stop"),
    SELL_STOP("Sell Stop");
    
    private final String displayName;
    
    TradeType(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
} 