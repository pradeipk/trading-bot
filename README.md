# Trading Bot Microservice

A Spring Boot microservice for automated trading with REST APIs for configuration and monitoring.

## Features

- **Automated Trading**: Implements multiple trading strategies (Mean Reversion, Momentum, Random)
- **REST API**: Complete REST API for trade management and monitoring
- **Real-time Market Data**: Simulated market data service (can be extended to real APIs)
- **Database Integration**: H2 in-memory database with JPA
- **Security**: Spring Security with basic authentication
- **Monitoring**: Spring Boot Actuator for health checks and metrics
- **Scheduled Trading**: Automated strategy execution every 30 seconds

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Spring Security**
- **H2 Database** (in-memory)
- **Maven**

## Project Structure

```
src/main/java/com/tradingbot/
├── TradingBotApplication.java          # Main application class
├── config/
│   └── SecurityConfig.java            # Security configuration
├── controller/
│   └── TradingController.java         # REST API endpoints
├── model/
│   ├── Trade.java                     # Trade entity
│   ├── TradeType.java                 # Trade type enum
│   ├── TradeStatus.java               # Trade status enum
│   └── TradingSignal.java             # Trading signal model
├── repository/
│   └── TradeRepository.java           # Data access layer
└── service/
    ├── TradingService.java            # Main trading service
    ├── MarketDataService.java         # Market data service
    └── TradingStrategyService.java    # Strategy implementation
```

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Running the Application

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd trading-bot-microservice
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**
   - Application: http://localhost:8080
   - API Base URL: http://localhost:8080/api/v1
   - H2 Console: http://localhost:8080/h2-console
   - Actuator: http://localhost:8080/actuator

### Default Credentials

- **Username**: admin
- **Password**: admin123

## API Endpoints

### Trading Operations

| Method | Endpoint | Description | Authentication |
|--------|----------|-------------|----------------|
| GET | `/api/v1/trading/trades` | Get all trades | Required |
| GET | `/api/v1/trading/trades/{id}` | Get trade by ID | Required |
| GET | `/api/v1/trading/trades/pair/{tradingPair}` | Get trades by pair | Required |
| GET | `/api/v1/trading/trades/status/{status}` | Get trades by status | Required |
| GET | `/api/v1/trading/trades/recent` | Get recent trades (24h) | Required |
| POST | `/api/v1/trading/execute` | Execute manual trade | Required |
| GET | `/api/v1/trading/statistics` | Get trading statistics | Required |
| GET | `/api/v1/trading/status` | Get bot status | Required |

### Zerodha API Operations

| Method | Endpoint | Description | Authentication |
|--------|----------|-------------|----------------|
| POST | `/api/v1/zerodha/initialize` | Initialize Zerodha API connection | Required |
| GET | `/api/v1/zerodha/price/{symbol}` | Get current price for symbol | Required |
| POST | `/api/v1/zerodha/order` | Place market order | Required |
| GET | `/api/v1/zerodha/orders` | Get order book | Required |
| GET | `/api/v1/zerodha/positions` | Get current positions | Required |
| GET | `/api/v1/zerodha/balance` | Get account balance | Required |
| GET | `/api/v1/zerodha/status` | Get API connection status | Required |

### Example API Usage

#### Get All Trades
```bash
curl -u admin:admin123 http://localhost:8080/api/v1/trading/trades
```

#### Execute a Trade
```bash
curl -X POST -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{
    "tradingPair": "BTC/USD",
    "tradeType": "BUY",
    "quantity": "0.001",
    "price": "45000.00",
    "strategy": "MANUAL"
  }' \
  http://localhost:8080/api/v1/trading/execute
```

#### Get Trading Statistics
```bash
curl -u admin:admin123 http://localhost:8080/api/v1/trading/statistics
```

### Zerodha API Examples

#### Initialize Zerodha API
```bash
curl -X POST -u admin:admin123 http://localhost:8080/api/v1/zerodha/initialize
```

#### Get Current Price
```bash
curl -u admin:admin123 http://localhost:8080/api/v1/zerodha/price/RELIANCE
```

#### Place Market Order
```bash
curl -X POST -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{
    "symbol": "RELIANCE",
    "transactionType": "BUY",
    "quantity": 10
  }' \
  http://localhost:8080/api/v1/zerodha/order
```

#### Get Order Book
```bash
curl -u admin:admin123 http://localhost:8080/api/v1/zerodha/orders
```

#### Get Account Balance
```bash
curl -u admin:admin123 http://localhost:8080/api/v1/zerodha/balance
```

## Trading Strategies

### 1. Mean Reversion
- **Logic**: Buy when price drops significantly, sell when price rises significantly
- **Trigger**: Price change > 3%
- **Execution**: Price change > 5%

### 2. Momentum
- **Logic**: Follow the trend (buy on upward momentum, sell on downward)
- **Trigger**: Price change > 1%
- **Execution**: Price change > 2%

### 3. Random
- **Logic**: Random buy/sell decisions for demonstration
- **Trigger**: 10% chance every cycle
- **Execution**: Always executes when triggered

## Configuration

The application can be configured via `application.yml`:

```yaml
trading:
  bot:
    enabled: true
    name: "TradingBot-v1.0"
    strategy: "MEAN_REVERSION"
    risk-management:
      max-position-size: 1000.0
      stop-loss-percentage: 2.0
      take-profit-percentage: 5.0
    trading-pairs:
      - "BTC/USD"
      - "ETH/USD"
      - "ADA/USD"
    update-interval: 30000 # 30 seconds

# Zerodha API Configuration
zerodha:
  api:
    key: "${ZERODHA_API_KEY:}"
    secret: "${ZERODHA_API_SECRET:}"
  user:
    id: "${ZERODHA_USER_ID:}"
    password: "${ZERODHA_USER_PASSWORD:}"
  pin: "${ZERODHA_PIN:}"
  enabled: true
```

### Environment Variables for Zerodha

Set the following environment variables for Zerodha API integration:

```bash
export ZERODHA_API_KEY="your_api_key"
export ZERODHA_API_SECRET="your_api_secret"
export ZERODHA_USER_ID="your_user_id"
export ZERODHA_USER_PASSWORD="your_password"
export ZERODHA_PIN="your_pin"
```

## Database

The application uses H2 in-memory database by default. You can:

- **View data**: Access H2 console at http://localhost:8080/h2-console
- **Database URL**: `jdbc:h2:mem:tradingdb`
- **Username**: `sa`
- **Password**: `password`

## Monitoring

### Health Check
```bash
curl http://localhost:8080/actuator/health
```

### Metrics
```bash
curl http://localhost:8080/actuator/metrics
```

### Application Info
```bash
curl http://localhost:8080/actuator/info
```

## Development

### Adding New Trading Strategies

1. Create a new strategy class implementing `TradingStrategy` interface
2. Add the strategy to `TradingStrategyService`
3. Configure the strategy in `application.yml`

### Connecting to Real Exchange APIs

1. Replace `MarketDataService` with real API integration
2. Update `TradingService.executeTrade()` to use real exchange APIs
3. Add proper error handling and rate limiting

### Database Migration

To use PostgreSQL instead of H2:

1. Update `application.yml` with PostgreSQL configuration
2. Add PostgreSQL dependency to `pom.xml`
3. Run database migrations

## Security

- Basic authentication is enabled
- CSRF is disabled for API endpoints
- H2 console access is permitted for development
- All trading endpoints require authentication

## Testing

Run tests with:
```bash
mvn test
```

## Docker Support

Build Docker image:
```bash
mvn spring-boot:build-image
```

Run with Docker:
```bash
docker run -p 8080:8080 trading-bot-microservice:1.0.0
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## License

This project is licensed under the MIT License.

## Disclaimer

This is a demonstration project for educational purposes. Do not use for real trading without proper testing and risk management. 