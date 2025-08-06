package com.tradingbot.service;

import com.tradingbot.model.Trade;
import com.tradingbot.model.TradeStatus;
import com.tradingbot.model.TradeType;
import com.tradingbot.model.TradingSignal;
import com.tradingbot.repository.TradeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for handling trading operations and strategy execution
 */
@Service
public class TradingService {
    
    private static final Logger logger = LoggerFactory.getLogger(TradingService.class);
    
    @Autowired
    private TradeRepository tradeRepository;
    
    @Autowired
    private MarketDataService marketDataService;
    
    @Autowired
    private TradingStrategyService strategyService;
    
    /**
     * Execute a trade based on the provided parameters
     */
    public Trade executeTrade(String tradingPair, TradeType tradeType, 
                            BigDecimal quantity, BigDecimal price, String strategy) {
        logger.info("Executing trade: {} {} {} at price {}", tradeType, quantity, tradingPair, price);
        
        Trade trade = new Trade(tradingPair, tradeType, quantity, price);
        trade.setStrategyUsed(strategy);
        
        try {
            // Simulate trade execution
            boolean success = simulateTradeExecution(trade);
            
            if (success) {
                trade.setStatus(TradeStatus.EXECUTED);
                logger.info("Trade executed successfully: {}", trade.getId());
            } else {
                trade.setStatus(TradeStatus.FAILED);
                logger.error("Trade execution failed: {}", trade.getId());
            }
            
            Trade savedTrade = tradeRepository.save(trade);
            logger.info("Trade saved with ID: {}", savedTrade.getId());
            
            return savedTrade;
            
        } catch (Exception e) {
            logger.error("Error executing trade: {}", e.getMessage(), e);
            trade.setStatus(TradeStatus.FAILED);
            trade.setNotes("Error: " + e.getMessage());
            return tradeRepository.save(trade);
        }
    }
    
    /**
     * Get all trades
     */
    public List<Trade> getAllTrades() {
        return tradeRepository.findAll();
    }
    
    /**
     * Get trade by ID
     */
    public Optional<Trade> getTradeById(Long id) {
        return tradeRepository.findById(id);
    }
    
    /**
     * Get trades by trading pair
     */
    public List<Trade> getTradesByPair(String tradingPair) {
        return tradeRepository.findByTradingPair(tradingPair);
    }
    
    /**
     * Get trades by status
     */
    public List<Trade> getTradesByStatus(TradeStatus status) {
        return tradeRepository.findByStatus(status);
    }
    
    /**
     * Get recent trades (last 24 hours)
     */
    public List<Trade> getRecentTrades() {
        LocalDateTime startTime = LocalDateTime.now().minusHours(24);
        return tradeRepository.findRecentTrades(startTime);
    }
    
    /**
     * Get trading statistics
     */
    public TradingStatistics getTradingStatistics() {
        TradingStatistics stats = new TradingStatistics();
        
        stats.setTotalTrades(tradeRepository.count());
        stats.setExecutedTrades(tradeRepository.countByStatus(TradeStatus.EXECUTED));
        stats.setFailedTrades(tradeRepository.countByStatus(TradeStatus.FAILED));
        stats.setPendingTrades(tradeRepository.countByStatus(TradeStatus.PENDING));
        
        BigDecimal totalAmount = tradeRepository.getTotalExecutedAmount();
        stats.setTotalAmount(totalAmount != null ? totalAmount : BigDecimal.ZERO);
        
        stats.setProfitableTrades(tradeRepository.findProfitableTrades().size());
        stats.setLossMakingTrades(tradeRepository.findLossMakingTrades().size());
        
        return stats;
    }
    
    /**
     * Scheduled method to run trading strategy
     * Runs every 30 seconds as configured in application.yml
     */
    @Scheduled(fixedDelayString = "${trading.bot.update-interval:30000}")
    public void runTradingStrategy() {
        logger.info("Running trading strategy...");
        
        try {
            // Get current market data
            List<String> tradingPairs = List.of("BTC/USD", "ETH/USD", "ADA/USD");
            
            for (String pair : tradingPairs) {
                BigDecimal currentPrice = marketDataService.getCurrentPrice(pair);
                
                if (currentPrice != null) {
                    // Analyze market conditions and generate signals
                    TradingSignal signal = strategyService.analyzeMarket(pair, currentPrice);
                    
                    if (signal != null && signal.shouldExecute()) {
                        // Execute trade based on signal
                        executeTrade(
                            pair,
                            signal.getTradeType(),
                            signal.getQuantity(),
                            signal.getPrice(),
                            signal.getStrategy()
                        );
                    }
                }
            }
            
        } catch (Exception e) {
            logger.error("Error running trading strategy: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Simulate trade execution (in real implementation, this would connect to exchange API)
     */
    private boolean simulateTradeExecution(Trade trade) {
        // Simulate 95% success rate
        double random = Math.random();
        return random < 0.95;
    }
    
    /**
     * Inner class for trading statistics
     */
    public static class TradingStatistics {
        private long totalTrades;
        private long executedTrades;
        private long failedTrades;
        private long pendingTrades;
        private BigDecimal totalAmount;
        private int profitableTrades;
        private int lossMakingTrades;
        
        // Getters and Setters
        public long getTotalTrades() { return totalTrades; }
        public void setTotalTrades(long totalTrades) { this.totalTrades = totalTrades; }
        
        public long getExecutedTrades() { return executedTrades; }
        public void setExecutedTrades(long executedTrades) { this.executedTrades = executedTrades; }
        
        public long getFailedTrades() { return failedTrades; }
        public void setFailedTrades(long failedTrades) { this.failedTrades = failedTrades; }
        
        public long getPendingTrades() { return pendingTrades; }
        public void setPendingTrades(long pendingTrades) { this.pendingTrades = pendingTrades; }
        
        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
        
        public int getProfitableTrades() { return profitableTrades; }
        public void setProfitableTrades(int profitableTrades) { this.profitableTrades = profitableTrades; }
        
        public int getLossMakingTrades() { return lossMakingTrades; }
        public void setLossMakingTrades(int lossMakingTrades) { this.lossMakingTrades = lossMakingTrades; }
    }
} 