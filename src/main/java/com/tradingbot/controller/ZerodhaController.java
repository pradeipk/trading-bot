package com.tradingbot.controller;

import com.tradingbot.service.ZerodhaApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * REST Controller for Zerodha API operations
 */
@RestController
@RequestMapping("/zerodha")
@CrossOrigin(origins = "*")
public class ZerodhaController {
    
    @Autowired
    private ZerodhaApiService zerodhaApiService;
    
    /**
     * Initialize Zerodha API connection
     */
    @PostMapping("/initialize")
    public ResponseEntity<Map<String, Object>> initializeApi() {
        try {
            boolean success = zerodhaApiService.initialize();
            Map<String, Object> response = Map.of(
                "success", success,
                "message", success ? "Zerodha API initialized successfully" : "Failed to initialize Zerodha API"
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = Map.of(
                "success", false,
                "message", "Error initializing Zerodha API: " + e.getMessage()
            );
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get current price for a symbol
     */
    @GetMapping("/price/{symbol}")
    public ResponseEntity<Map<String, Object>> getCurrentPrice(@PathVariable String symbol) {
        try {
            BigDecimal price = zerodhaApiService.getCurrentPrice(symbol);
            Map<String, Object> response = Map.of(
                "symbol", symbol,
                "price", price != null ? price.toString() : "N/A",
                "success", price != null
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = Map.of(
                "symbol", symbol,
                "price", "N/A",
                "success", false,
                "error", e.getMessage()
            );
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Place a market order
     */
    @PostMapping("/order")
    public ResponseEntity<Map<String, Object>> placeOrder(@RequestBody OrderRequest request) {
        try {
            boolean success = zerodhaApiService.placeMarketOrder(
                request.getSymbol(),
                request.getTransactionType(),
                request.getQuantity()
            );
            
            Map<String, Object> response = Map.of(
                "symbol", request.getSymbol(),
                "transactionType", request.getTransactionType(),
                "quantity", request.getQuantity(),
                "success", success,
                "message", success ? "Order placed successfully" : "Failed to place order"
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = Map.of(
                "symbol", request.getSymbol(),
                "success", false,
                "error", e.getMessage()
            );
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get order book
     */
    @GetMapping("/orders")
    public ResponseEntity<Map<String, Object>> getOrderBook() {
        try {
            Map<String, Object> orderBook = zerodhaApiService.getOrderBook();
            return ResponseEntity.ok(orderBook);
        } catch (Exception e) {
            Map<String, Object> response = Map.of(
                "success", false,
                "error", e.getMessage()
            );
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get positions
     */
    @GetMapping("/positions")
    public ResponseEntity<Map<String, Object>> getPositions() {
        try {
            Map<String, Object> positions = zerodhaApiService.getPositions();
            return ResponseEntity.ok(positions);
        } catch (Exception e) {
            Map<String, Object> response = Map.of(
                "success", false,
                "error", e.getMessage()
            );
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get account balance
     */
    @GetMapping("/balance")
    public ResponseEntity<Map<String, Object>> getAccountBalance() {
        try {
            Map<String, Object> balance = zerodhaApiService.getAccountBalance();
            return ResponseEntity.ok(balance);
        } catch (Exception e) {
            Map<String, Object> response = Map.of(
                "success", false,
                "error", e.getMessage()
            );
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Get API status
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getApiStatus() {
        try {
            boolean isConnected = zerodhaApiService.isApiConnected();
            Map<String, Object> response = Map.of(
                "connected", isConnected,
                "status", isConnected ? "CONNECTED" : "DISCONNECTED",
                "timestamp", System.currentTimeMillis()
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = Map.of(
                "connected", false,
                "status", "ERROR",
                "error", e.getMessage(),
                "timestamp", System.currentTimeMillis()
            );
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Inner class for order request
     */
    public static class OrderRequest {
        private String symbol;
        private String transactionType; // BUY or SELL
        private int quantity;
        
        // Getters and Setters
        public String getSymbol() { return symbol; }
        public void setSymbol(String symbol) { this.symbol = symbol; }
        
        public String getTransactionType() { return transactionType; }
        public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
        
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
    }
} 