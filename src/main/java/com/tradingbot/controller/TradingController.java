package com.tradingbot.controller;

import com.tradingbot.model.Trade;
import com.tradingbot.model.TradeStatus;
import com.tradingbot.model.TradeType;
import com.tradingbot.service.TradingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST Controller for trading bot operations
 */
@RestController
@RequestMapping("/trading")
@CrossOrigin(origins = "*")
public class TradingController {
    
    @Autowired
    private TradingService tradingService;
    
    /**
     * Get all trades
     */
    @GetMapping("/trades")
    public ResponseEntity<List<Trade>> getAllTrades() {
        List<Trade> trades = tradingService.getAllTrades();
        return ResponseEntity.ok(trades);
    }
    
    /**
     * Get trade by ID
     */
    @GetMapping("/trades/{id}")
    public ResponseEntity<Trade> getTradeById(@PathVariable Long id) {
        Optional<Trade> trade = tradingService.getTradeById(id);
        return trade.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Get trades by trading pair
     */
    @GetMapping("/trades/pair/{tradingPair}")
    public ResponseEntity<List<Trade>> getTradesByPair(@PathVariable String tradingPair) {
        List<Trade> trades = tradingService.getTradesByPair(tradingPair);
        return ResponseEntity.ok(trades);
    }
    
    /**
     * Get trades by status
     */
    @GetMapping("/trades/status/{status}")
    public ResponseEntity<List<Trade>> getTradesByStatus(@PathVariable TradeStatus status) {
        List<Trade> trades = tradingService.getTradesByStatus(status);
        return ResponseEntity.ok(trades);
    }
    
    /**
     * Get recent trades (last 24 hours)
     */
    @GetMapping("/trades/recent")
    public ResponseEntity<List<Trade>> getRecentTrades() {
        List<Trade> trades = tradingService.getRecentTrades();
        return ResponseEntity.ok(trades);
    }
    
    /**
     * Execute a manual trade
     */
    @PostMapping("/execute")
    public ResponseEntity<Trade> executeTrade(@RequestBody TradeRequest request) {
        try {
            Trade trade = tradingService.executeTrade(
                request.getTradingPair(),
                request.getTradeType(),
                request.getQuantity(),
                request.getPrice(),
                request.getStrategy()
            );
            return ResponseEntity.ok(trade);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Get trading statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<TradingService.TradingStatistics> getTradingStatistics() {
        TradingService.TradingStatistics stats = tradingService.getTradingStatistics();
        return ResponseEntity.ok(stats);
    }
    
    /**
     * Get bot status
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getBotStatus() {
        Map<String, Object> status = Map.of(
            "botName", "TradingBot-v1.0",
            "status", "RUNNING",
            "uptime", System.currentTimeMillis(),
            "lastUpdate", System.currentTimeMillis(),
            "activeStrategies", List.of("MEAN_REVERSION", "MOMENTUM", "RANDOM")
        );
        return ResponseEntity.ok(status);
    }
    
    /**
     * Inner class for trade request
     */
    public static class TradeRequest {
        private String tradingPair;
        private TradeType tradeType;
        private BigDecimal quantity;
        private BigDecimal price;
        private String strategy;
        
        // Getters and Setters
        public String getTradingPair() { return tradingPair; }
        public void setTradingPair(String tradingPair) { this.tradingPair = tradingPair; }
        
        public TradeType getTradeType() { return tradeType; }
        public void setTradeType(TradeType tradeType) { this.tradeType = tradeType; }
        
        public BigDecimal getQuantity() { return quantity; }
        public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
        
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        
        public String getStrategy() { return strategy; }
        public void setStrategy(String strategy) { this.strategy = strategy; }
    }
} 