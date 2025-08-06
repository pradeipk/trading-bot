package com.tradingbot.service;

import com.tradingbot.model.TradeType;
import com.tradingbot.model.TradingSignal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Service for handling trading strategies and signal generation
 */
@Service
public class TradingStrategyService {
    
    private static final Logger logger = LoggerFactory.getLogger(TradingStrategyService.class);
    
    @Autowired
    private MarketDataService marketDataService;
    
    private final Random random = new Random();
    private final Map<String, BigDecimal> lastPrices = new HashMap<>();
    
    /**
     * Analyze market conditions and generate trading signals
     */
    public TradingSignal analyzeMarket(String tradingPair, BigDecimal currentPrice) {
        try {
            logger.debug("Analyzing market for {} at price {}", tradingPair, currentPrice);
            
            // Get previous price for comparison
            BigDecimal previousPrice = lastPrices.get(tradingPair);
            lastPrices.put(tradingPair, currentPrice);
            
            if (previousPrice == null) {
                logger.debug("No previous price available for {}, skipping analysis", tradingPair);
                return null;
            }
            
            // Calculate price change
            BigDecimal priceChange = currentPrice.subtract(previousPrice);
            BigDecimal priceChangePercent = priceChange.divide(previousPrice, 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            
            // Apply different strategies based on market conditions
            TradingSignal signal = null;
            
            // Mean reversion strategy
            if (Math.abs(priceChangePercent.doubleValue()) > 3.0) {
                signal = generateMeanReversionSignal(tradingPair, currentPrice, priceChangePercent);
            }
            // Momentum strategy
            else if (Math.abs(priceChangePercent.doubleValue()) > 1.0) {
                signal = generateMomentumSignal(tradingPair, currentPrice, priceChangePercent);
            }
            // Random strategy for demonstration
            else if (random.nextDouble() < 0.1) { // 10% chance
                signal = generateRandomSignal(tradingPair, currentPrice);
            }
            
            if (signal != null) {
                logger.info("Generated trading signal for {}: {}", tradingPair, signal);
            }
            
            return signal;
            
        } catch (Exception e) {
            logger.error("Error analyzing market for {}: {}", tradingPair, e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Generate mean reversion trading signal
     */
    private TradingSignal generateMeanReversionSignal(String tradingPair, BigDecimal currentPrice, BigDecimal priceChangePercent) {
        // Mean reversion: if price dropped significantly, buy; if rose significantly, sell
        TradeType tradeType = priceChangePercent.compareTo(BigDecimal.ZERO) > 0 ? TradeType.SELL : TradeType.BUY;
        
        // Calculate quantity based on price volatility
        BigDecimal quantity = calculateQuantity(currentPrice, Math.abs(priceChangePercent.doubleValue()));
        
        return new TradingSignal(
            tradingPair,
            tradeType,
            quantity,
            currentPrice,
            "MEAN_REVERSION",
            Math.abs(priceChangePercent.doubleValue()) > 5.0 // Execute if change > 5%
        );
    }
    
    /**
     * Generate momentum trading signal
     */
    private TradingSignal generateMomentumSignal(String tradingPair, BigDecimal currentPrice, BigDecimal priceChangePercent) {
        // Momentum: follow the trend
        TradeType tradeType = priceChangePercent.compareTo(BigDecimal.ZERO) > 0 ? TradeType.BUY : TradeType.SELL;
        
        // Calculate quantity based on momentum strength
        BigDecimal quantity = calculateQuantity(currentPrice, Math.abs(priceChangePercent.doubleValue()));
        
        return new TradingSignal(
            tradingPair,
            tradeType,
            quantity,
            currentPrice,
            "MOMENTUM",
            Math.abs(priceChangePercent.doubleValue()) > 2.0 // Execute if change > 2%
        );
    }
    
    /**
     * Generate random trading signal for demonstration
     */
    private TradingSignal generateRandomSignal(String tradingPair, BigDecimal currentPrice) {
        TradeType tradeType = random.nextBoolean() ? TradeType.BUY : TradeType.SELL;
        BigDecimal quantity = calculateQuantity(currentPrice, 1.0);
        
        return new TradingSignal(
            tradingPair,
            tradeType,
            quantity,
            currentPrice,
            "RANDOM",
            true
        );
    }
    
    /**
     * Calculate trading quantity based on price and volatility
     */
    private BigDecimal calculateQuantity(BigDecimal price, double volatility) {
        // Base quantity calculation
        BigDecimal baseQuantity = BigDecimal.valueOf(100).divide(price, 8, BigDecimal.ROUND_HALF_UP);
        
        // Adjust for volatility (higher volatility = smaller position)
        double volatilityFactor = Math.max(0.1, 1.0 - (volatility / 10.0));
        
        return baseQuantity.multiply(BigDecimal.valueOf(volatilityFactor));
    }
    
    /**
     * Get strategy performance metrics
     */
    public Map<String, Object> getStrategyPerformance() {
        Map<String, Object> performance = new HashMap<>();
        
        // Simulate performance metrics
        performance.put("meanReversionSuccessRate", 0.65);
        performance.put("momentumSuccessRate", 0.58);
        performance.put("randomSuccessRate", 0.45);
        performance.put("totalSignalsGenerated", lastPrices.size() * 10);
        
        return performance;
    }
} 