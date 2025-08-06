package com.tradingbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Service for handling market data and price information
 * In a real implementation, this would connect to external market data APIs
 */
@Service
public class MarketDataService {
    
    private static final Logger logger = LoggerFactory.getLogger(MarketDataService.class);
    
    private final Map<String, BigDecimal> priceCache = new HashMap<>();
    private final Random random = new Random();
    
    // Simulated base prices for different trading pairs
    private static final Map<String, BigDecimal> BASE_PRICES = Map.of(
        "BTC/USD", new BigDecimal("45000.00"),
        "ETH/USD", new BigDecimal("3200.00"),
        "ADA/USD", new BigDecimal("0.45")
    );
    
    /**
     * Get current price for a trading pair
     */
    public BigDecimal getCurrentPrice(String tradingPair) {
        try {
            // In real implementation, this would fetch from external API
            BigDecimal basePrice = BASE_PRICES.get(tradingPair);
            if (basePrice == null) {
                logger.warn("No base price found for trading pair: {}", tradingPair);
                return null;
            }
            
            // Simulate price volatility (±5%)
            double volatility = (random.nextDouble() - 0.5) * 0.1; // ±5%
            BigDecimal currentPrice = basePrice.multiply(BigDecimal.valueOf(1 + volatility));
            
            // Cache the price
            priceCache.put(tradingPair, currentPrice);
            
            logger.debug("Current price for {}: {}", tradingPair, currentPrice);
            return currentPrice;
            
        } catch (Exception e) {
            logger.error("Error getting current price for {}: {}", tradingPair, e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Get historical prices for a trading pair
     */
    public Map<String, BigDecimal> getHistoricalPrices(String tradingPair, int periods) {
        Map<String, BigDecimal> historicalPrices = new HashMap<>();
        
        for (int i = 0; i < periods; i++) {
            BigDecimal basePrice = BASE_PRICES.get(tradingPair);
            if (basePrice != null) {
                double volatility = (random.nextDouble() - 0.5) * 0.1;
                BigDecimal price = basePrice.multiply(BigDecimal.valueOf(1 + volatility));
                historicalPrices.put("period_" + i, price);
            }
        }
        
        return historicalPrices;
    }
    
    /**
     * Get price change percentage for a trading pair
     */
    public BigDecimal getPriceChangePercentage(String tradingPair) {
        BigDecimal currentPrice = getCurrentPrice(tradingPair);
        BigDecimal basePrice = BASE_PRICES.get(tradingPair);
        
        if (currentPrice != null && basePrice != null) {
            return currentPrice.subtract(basePrice)
                    .divide(basePrice, 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }
        
        return BigDecimal.ZERO;
    }
    
    /**
     * Check if market is volatile (price change > 2%)
     */
    public boolean isMarketVolatile(String tradingPair) {
        BigDecimal priceChange = getPriceChangePercentage(tradingPair);
        return priceChange.abs().compareTo(BigDecimal.valueOf(2)) > 0;
    }
    
    /**
     * Get cached price for a trading pair
     */
    public BigDecimal getCachedPrice(String tradingPair) {
        return priceCache.get(tradingPair);
    }
    
    /**
     * Clear price cache
     */
    public void clearPriceCache() {
        priceCache.clear();
        logger.info("Price cache cleared");
    }
} 