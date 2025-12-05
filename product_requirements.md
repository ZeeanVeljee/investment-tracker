# Investment Tracker - Requirements Document

## 1. Project Overview
Build a personal investment tracker web application that allows users to manage their investment positions across stocks, cryptocurrencies, and commodities. The application will track live prices and display net worth in multiple denominations, with a focus on gold and bitcoin as alternative value metrics.

## 2. Core Features

### 2.1 Position Management
*   **Add Position**: Users can add new investment positions with:
    *   Ticker/Symbol (e.g., AAPL, BTC, GLD)
    *   Quantity (number of shares/units)
    *   Purchase Price (price per unit at time of purchase)
*   **Update Position**: Users can modify existing positions (quantity, purchase price)
*   **Delete Position**: Users can remove positions from their portfolio
*   **Position Types**: Support for stocks, cryptocurrencies, and commodities

### 2.2 Portfolio Overview
*   **Summed View**: Display aggregated portfolio information including:
    *   Total portfolio value (in base currency, e.g., USD)
    *   Total cost basis
    *   Unrealized gains/losses (absolute and percentage)
    *   Number of positions
*   **Position List**: Display all positions with:
    *   Current price
    *   Current value (quantity × current price)
    *   Gain/loss per position
    *   Gain/loss percentage per position

### 2.3 Live Price Updates
*   Fetch real-time or near-real-time prices for all positions
*   **Update frequency**: Every few seconds to minutes (configurable for MVP)
*   **Support for multiple asset types**:
    *   **Stocks**: US and international equities
    *   **Cryptocurrencies**: Major coins (BTC, ETH, etc.)
    *   **Commodities**: Gold, silver, oil, etc.
*   **Price data source**: Free APIs initially (e.g., Alpha Vantage, CoinGecko, Yahoo Finance)
*   **Graceful handling** of API rate limits and errors

### 2.4 Net Worth Visualization
*   **Primary Feature**: Display net worth in alternative denominations
    *   Net worth in Gold (oz)
    *   Net worth in Bitcoin (BTC)
    *   Net worth in base currency (USD)
*   Real-time conversion using current gold and bitcoin prices
*   Visual indicators showing how net worth changes in these denominations

### 2.5 User Interface
*   **Design**: Modern, fresh, and clean interface
*   **Theme**: Dark theme as default (with option for light theme in future)
*   **Responsive**: Works on desktop and mobile devices
*   **User Experience**: Intuitive navigation and clear data presentation

## 3. Technical Requirements

### 3.1 Technology Stack
*   **Frontend**: React.js
*   **Backend**: Node.js with Express
*   **Database**: To be determined (SQLite for MVP, PostgreSQL for production)
*   **State Management**: React Context API or Redux (to be determined)
*   **Styling**: CSS-in-JS or modern CSS framework (e.g., Tailwind CSS, styled-components)

### 3.2 Data Storage
*   Store user positions locally or in database
*   Cache price data to minimize API calls
*   Store historical price snapshots (optional for MVP)

### 3.3 API Integration
*   **Stock Prices**: Alpha Vantage API or Yahoo Finance (free tier)
*   **Crypto Prices**: CoinGecko API (free tier)
*   **Commodity Prices**: Alpha Vantage or alternative free APIs
*   **Gold/Bitcoin Prices**: For net worth conversion calculations
*   Implement API key management and rate limiting

### 3.4 Performance Considerations
*   Optimize API calls to balance freshness vs. cost
*   Implement caching strategies
*   Lazy loading for large portfolios
*   Efficient re-rendering on price updates

## 4. MVP Scope

### In Scope
*   Basic CRUD operations for positions
*   Live price fetching (with reasonable update intervals)
*   Portfolio summary view
*   Net worth in USD, Gold, and Bitcoin
*   Dark theme UI
*   Single-user application (local storage or simple authentication)

### Out of Scope (Future Enhancements)
*   Multi-user support
*   Historical charts and analytics
*   Transaction history
*   Tax reporting features
*   Advanced portfolio analytics (Sharpe ratio, etc.)
*   Mobile native apps
*   Real-time notifications
*   Import/export functionality

## 5. User Stories
*   As a user, I want to add a new position so that I can track my investments
*   As a user, I want to see all my positions in one view so that I can understand my portfolio at a glance
*   As a user, I want to see live prices for my positions so that I know their current value
*   As a user, I want to see my net worth in gold and bitcoin so that I can understand my wealth in alternative currencies
*   As a user, I want to update or delete positions so that I can keep my portfolio accurate
*   As a user, I want a modern dark-themed interface so that the app is pleasant to use

## 6. Success Criteria
*   Users can successfully add, update, and delete positions
*   Price updates occur within the configured interval
*   Net worth calculations are accurate in all three denominations
*   UI is responsive and visually appealing
*   Application handles API errors gracefully
*   Performance is acceptable with reasonable number of positions (< 50)

## 7. Future Considerations
*   Performance optimization for larger portfolios
*   Cost optimization for API usage
*   Additional asset types
*   Historical tracking and charts
*   Export functionality
*   Mobile app version
