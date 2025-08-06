package com.tradingbot.repository;

import com.tradingbot.model.Trade;
import com.tradingbot.model.TradeStatus;
import com.tradingbot.model.TradeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Trade entity
 * Provides data access methods for trade operations
 */
@Repository
public interface TradeRepository extends JpaRepository<Trade, Long> {
    
    /**
     * Find trades by trading pair
     */
    List<Trade> findByTradingPair(String tradingPair);
    
    /**
     * Find trades by status
     */
    List<Trade> findByStatus(TradeStatus status);
    
    /**
     * Find trades by trade type
     */
    List<Trade> findByTradeType(TradeType tradeType);
    
    /**
     * Find trades executed between two dates
     */
    List<Trade> findByExecutionTimeBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * Find trades by trading pair and status
     */
    List<Trade> findByTradingPairAndStatus(String tradingPair, TradeStatus status);
    
    /**
     * Find trades by trading pair and trade type
     */
    List<Trade> findByTradingPairAndTradeType(String tradingPair, TradeType tradeType);
    
    /**
     * Find trades with total amount greater than specified value
     */
    List<Trade> findByTotalAmountGreaterThan(BigDecimal amount);
    
    /**
     * Find trades with total amount less than specified value
     */
    List<Trade> findByTotalAmountLessThan(BigDecimal amount);
    
    /**
     * Find trades by strategy used
     */
    List<Trade> findByStrategyUsed(String strategyUsed);
    
    /**
     * Count trades by status
     */
    long countByStatus(TradeStatus status);
    
    /**
     * Count trades by trading pair
     */
    long countByTradingPair(String tradingPair);
    
    /**
     * Get total amount of all executed trades
     */
    @Query("SELECT SUM(t.totalAmount) FROM Trade t WHERE t.status = 'EXECUTED'")
    BigDecimal getTotalExecutedAmount();
    
    /**
     * Get total amount of executed trades for a specific trading pair
     */
    @Query("SELECT SUM(t.totalAmount) FROM Trade t WHERE t.status = 'EXECUTED' AND t.tradingPair = :tradingPair")
    BigDecimal getTotalExecutedAmountByTradingPair(@Param("tradingPair") String tradingPair);
    
    /**
     * Get recent trades (last 24 hours)
     */
    @Query("SELECT t FROM Trade t WHERE t.executionTime >= :startTime ORDER BY t.executionTime DESC")
    List<Trade> findRecentTrades(@Param("startTime") LocalDateTime startTime);
    
    /**
     * Get profitable trades (where total amount is positive)
     */
    @Query("SELECT t FROM Trade t WHERE t.status = 'EXECUTED' AND t.totalAmount > 0")
    List<Trade> findProfitableTrades();
    
    /**
     * Get loss-making trades (where total amount is negative)
     */
    @Query("SELECT t FROM Trade t WHERE t.status = 'EXECUTED' AND t.totalAmount < 0")
    List<Trade> findLossMakingTrades();
} 