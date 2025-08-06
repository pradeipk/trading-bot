package com.tradingbot.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.apache.commons.codec.digest.DigestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;

/**
 * Service for integrating with Zerodha API
 * Handles authentication, market data, and trading operations
 */
@Service
public class ZerodhaApiService {
    
    private static final Logger logger = LoggerFactory.getLogger(ZerodhaApiService.class);
    
    private static final String BASE_URL = "https://api.kite.trade";
    private static final String LOGIN_URL = "https://kite.trade/connect/login";
    private static final String API_KEY_HEADER = "X-Kite-Version";
    private static final String API_VERSION = "3";
    
    @Value("${zerodha.api.key:}")
    private String apiKey;
    
    @Value("${zerodha.api.secret:}")
    private String apiSecret;
    
    @Value("${zerodha.user.id:}")
    private String userId;
    
    @Value("${zerodha.user.password:}")
    private String userPassword;
    
    @Value("${zerodha.pin:}")
    private String pin;
    
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private String accessToken;
    private String publicToken;
    private LocalDateTime tokenExpiry;
    
    public ZerodhaApiService() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(new HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
                .build();
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * Initialize Zerodha API connection
     */
    public boolean initialize() {
        try {
            logger.info("Initializing Zerodha API connection...");
            
            // Step 1: Get login URL
            String loginUrl = getLoginUrl();
            logger.info("Login URL: {}", loginUrl);
            
            // Step 2: Authenticate and get request token
            String requestToken = authenticate();
            if (requestToken == null) {
                logger.error("Failed to authenticate with Zerodha");
                return false;
            }
            
            // Step 3: Get access token
            boolean tokenSuccess = getAccessToken(requestToken);
            if (!tokenSuccess) {
                logger.error("Failed to get access token");
                return false;
            }
            
            logger.info("Zerodha API initialized successfully");
            return true;
            
        } catch (Exception e) {
            logger.error("Error initializing Zerodha API: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Get login URL for Zerodha
     */
    private String getLoginUrl() {
        return LOGIN_URL + "?api_key=" + apiKey + "&v=3";
    }
    
    /**
     * Authenticate with Zerodha
     */
    private String authenticate() {
        try {
            // This is a simplified authentication flow
            // In real implementation, you would need to handle the full OAuth flow
            logger.warn("Authentication requires manual intervention in browser");
            return null;
        } catch (Exception e) {
            logger.error("Authentication failed: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Get access token using request token
     */
    private boolean getAccessToken(String requestToken) {
        try {
            String checksum = generateChecksum(apiKey + requestToken + apiSecret);
            
            RequestBody formBody = new FormBody.Builder()
                    .add("api_key", apiKey)
                    .add("request_token", requestToken)
                    .add("checksum", checksum)
                    .build();
            
            Request request = new Request.Builder()
                    .url(BASE_URL + "/session/token")
                    .post(formBody)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonNode jsonResponse = objectMapper.readTree(response.body().string());
                    
                    if (jsonResponse.has("data")) {
                        JsonNode data = jsonResponse.get("data");
                        this.accessToken = data.get("access_token").asText();
                        this.publicToken = data.get("public_token").asText();
                        
                        // Set token expiry (typically 24 hours)
                        this.tokenExpiry = LocalDateTime.now().plusHours(23);
                        
                        logger.info("Access token obtained successfully");
                        return true;
                    }
                }
            }
            
            logger.error("Failed to get access token");
            return false;
            
        } catch (Exception e) {
            logger.error("Error getting access token: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Generate checksum for API calls
     */
    private String generateChecksum(String data) {
        return DigestUtils.sha256Hex(data);
    }
    
    /**
     * Get current market price for a symbol
     */
    public BigDecimal getCurrentPrice(String symbol) {
        try {
            if (!isTokenValid()) {
                logger.warn("Token expired, reinitializing...");
                initialize();
            }
            
            Request request = new Request.Builder()
                    .url(BASE_URL + "/quote/ltp?i=NSE:" + symbol)
                    .addHeader("Authorization", "token " + apiKey + ":" + accessToken)
                    .addHeader(API_KEY_HEADER, API_VERSION)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonNode jsonResponse = objectMapper.readTree(response.body().string());
                    
                    if (jsonResponse.has("data")) {
                        JsonNode data = jsonResponse.get("data");
                        if (data.has("NSE:" + symbol)) {
                            JsonNode symbolData = data.get("NSE:" + symbol);
                            return new BigDecimal(symbolData.get("last_price").asText());
                        }
                    }
                }
            }
            
            logger.warn("Failed to get price for symbol: {}", symbol);
            return null;
            
        } catch (Exception e) {
            logger.error("Error getting current price for {}: {}", symbol, e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Place a market order
     */
    public boolean placeMarketOrder(String symbol, String transactionType, int quantity) {
        try {
            if (!isTokenValid()) {
                logger.warn("Token expired, reinitializing...");
                initialize();
            }
            
            String checksum = generateChecksum(apiKey + "order" + apiSecret);
            
            RequestBody formBody = new FormBody.Builder()
                    .add("api_key", apiKey)
                    .add("access_token", accessToken)
                    .add("tradingsymbol", symbol)
                    .add("exchange", "NSE")
                    .add("transaction_type", transactionType)
                    .add("quantity", String.valueOf(quantity))
                    .add("product", "CNC")
                    .add("order_type", "MARKET")
                    .add("checksum", checksum)
                    .build();
            
            Request request = new Request.Builder()
                    .url(BASE_URL + "/orders/regular")
                    .post(formBody)
                    .addHeader(API_KEY_HEADER, API_VERSION)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonNode jsonResponse = objectMapper.readTree(response.body().string());
                    
                    if (jsonResponse.has("data")) {
                        JsonNode data = jsonResponse.get("data");
                        String orderId = data.get("order_id").asText();
                        logger.info("Order placed successfully. Order ID: {}", orderId);
                        return true;
                    }
                }
            }
            
            logger.error("Failed to place order for symbol: {}", symbol);
            return false;
            
        } catch (Exception e) {
            logger.error("Error placing order for {}: {}", symbol, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Get order book
     */
    public Map<String, Object> getOrderBook() {
        try {
            if (!isTokenValid()) {
                logger.warn("Token expired, reinitializing...");
                initialize();
            }
            
            Request request = new Request.Builder()
                    .url(BASE_URL + "/orders")
                    .addHeader("Authorization", "token " + apiKey + ":" + accessToken)
                    .addHeader(API_KEY_HEADER, API_VERSION)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonNode jsonResponse = objectMapper.readTree(response.body().string());
                    
                    Map<String, Object> orderBook = new HashMap<>();
                    if (jsonResponse.has("data")) {
                        orderBook.put("orders", jsonResponse.get("data"));
                    }
                    return orderBook;
                }
            }
            
            logger.warn("Failed to get order book");
            return new HashMap<>();
            
        } catch (Exception e) {
            logger.error("Error getting order book: {}", e.getMessage(), e);
            return new HashMap<>();
        }
    }
    
    /**
     * Get positions
     */
    public Map<String, Object> getPositions() {
        try {
            if (!isTokenValid()) {
                logger.warn("Token expired, reinitializing...");
                initialize();
            }
            
            Request request = new Request.Builder()
                    .url(BASE_URL + "/portfolio/positions")
                    .addHeader("Authorization", "token " + apiKey + ":" + accessToken)
                    .addHeader(API_KEY_HEADER, API_VERSION)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonNode jsonResponse = objectMapper.readTree(response.body().string());
                    
                    Map<String, Object> positions = new HashMap<>();
                    if (jsonResponse.has("data")) {
                        positions.put("positions", jsonResponse.get("data"));
                    }
                    return positions;
                }
            }
            
            logger.warn("Failed to get positions");
            return new HashMap<>();
            
        } catch (Exception e) {
            logger.error("Error getting positions: {}", e.getMessage(), e);
            return new HashMap<>();
        }
    }
    
    /**
     * Check if access token is valid
     */
    private boolean isTokenValid() {
        return accessToken != null && tokenExpiry != null && 
               LocalDateTime.now().isBefore(tokenExpiry);
    }
    
    /**
     * Get account balance
     */
    public Map<String, Object> getAccountBalance() {
        try {
            if (!isTokenValid()) {
                logger.warn("Token expired, reinitializing...");
                initialize();
            }
            
            Request request = new Request.Builder()
                    .url(BASE_URL + "/user/margins")
                    .addHeader("Authorization", "token " + apiKey + ":" + accessToken)
                    .addHeader(API_KEY_HEADER, API_VERSION)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonNode jsonResponse = objectMapper.readTree(response.body().string());
                    
                    Map<String, Object> balance = new HashMap<>();
                    if (jsonResponse.has("data")) {
                        balance.put("balance", jsonResponse.get("data"));
                    }
                    return balance;
                }
            }
            
            logger.warn("Failed to get account balance");
            return new HashMap<>();
            
        } catch (Exception e) {
            logger.error("Error getting account balance: {}", e.getMessage(), e);
            return new HashMap<>();
        }
    }
    
    /**
     * Get API status
     */
    public boolean isApiConnected() {
        return isTokenValid();
    }
} 