# Investment Tracker Backend

A simple Java backend for tracking investment positions with SQLite and Polygon.io price integration.

## Setup

1. **Install dependencies:**
   ```bash
   mvn clean install
   ```

2. **Set Polygon API Key:**
   
   Create a `.env` file in the backend directory:
   ```bash
   echo "POLYGON_API_KEY=your_api_key_here" > backend/.env
   ```
   
   Or export as environment variable:
   ```bash
   export POLYGON_API_KEY=your_api_key_here
   ```
   
   **Note:** The `.env` file is gitignored for security.

3. **Run the application:**
   ```bash
   mvn exec:java -Dexec.mainClass="com.example.investmenttracker.InvestmentTrackerApplication"
   ```

   Or:
   ```bash
   java -cp target/classes:target/dependency/* com.example.investmenttracker.InvestmentTrackerApplication
   ```

## API Endpoints

- `GET /health` - Health check
- `GET /api/positions` - Get all positions
- `GET /api/positions/{id}` - Get position by ID
- `GET /api/positions/type/{type}` - Get positions by type (STOCK, CRYPTO, COMMODITY, CASH)
- `POST /api/positions` - Create new position
- `PUT /api/positions/{id}` - Update position
- `DELETE /api/positions/{id}` - Delete position
- `GET /api/prices/{symbol}` - Get current price from Polygon.io

## Polygon.io API

The backend proxies price requests to Polygon.io. You'll need:
1. A Polygon.io account (sign up at https://polygon.io)
2. An API key from your dashboard
3. Set the `POLYGON_API_KEY` environment variable

**Note:** The free tier has rate limits. For production, consider:
- Caching price responses
- Using websockets for real-time data
- Implementing rate limiting

## Database

SQLite database file: `investment-tracker.db` (created automatically)

## Testing

Run unit tests:
```bash
mvn test
```

