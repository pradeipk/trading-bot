package com.tradingbot.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity representing a trade executed by the trading bot
 */
@Entity
@Table(name = "trades")
public class Trade {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull
    @Column(name = "trading_pair", nullable = false)
    private String tradingPair;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "trade_type", nullable = false)
    private TradeType tradeType;
    
    @NotNull
    @Positive
    @Column(name = "quantity", nullable = false, precision = 19, scale = 8)
    private BigDecimal quantity;
    
    @NotNull
    @Positive
    @Column(name = "price", nullable = false, precision = 19, scale = 8)
    private BigDecimal price;
    
    @Column(name = "total_amount", precision = 19, scale = 8)
    private BigDecimal totalAmount;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private TradeStatus status;
    
    @Column(name = "execution_time")
    private LocalDateTime executionTime;
    
    @Column(name = "strategy_used")
    private String strategyUsed;
    
    @Column(name = "notes", length = 1000)
    private String notes;
    
    // Constructors
    public Trade() {}
    
    public Trade(String tradingPair, TradeType tradeType, BigDecimal quantity, BigDecimal price) {
        this.tradingPair = tradingPair;
        this.tradeType = tradeType;
        this.quantity = quantity;
        this.price = price;
        this.totalAmount = quantity.multiply(price);
        this.status = TradeStatus.PENDING;
        this.executionTime = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTradingPair() {
        return tradingPair;
    }
    
    public void setTradingPair(String tradingPair) {
        this.tradingPair = tradingPair;
    }
    
    public TradeType getTradeType() {
        return tradeType;
    }
    
    public void setTradeType(TradeType tradeType) {
        this.tradeType = tradeType;
    }
    
    public BigDecimal getQuantity() {
        return quantity;
    }
    
    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public TradeStatus getStatus() {
        return status;
    }
    
    public void setStatus(TradeStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getExecutionTime() {
        return executionTime;
    }
    
    public void setExecutionTime(LocalDateTime executionTime) {
        this.executionTime = executionTime;
    }
    
    public String getStrategyUsed() {
        return strategyUsed;
    }
    
    public void setStrategyUsed(String strategyUsed) {
        this.strategyUsed = strategyUsed;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    @Override
    public String toString() {
        return "Trade{" +
                "id=" + id +
                ", tradingPair='" + tradingPair + '\'' +
                ", tradeType=" + tradeType +
                ", quantity=" + quantity +
                ", price=" + price +
                ", totalAmount=" + totalAmount +
                ", status=" + status +
                ", executionTime=" + executionTime +
                '}';
    }
} 