# Investment Tracker

A personal investment tracker with a Java backend and React frontend. Tracks stock, crypto, and commodity positions with live price data from Polygon.io.

## Architecture

- **Backend**: Plain Java with SQLite (JDBC), Jetty HTTP server
- **Frontend**: React with TypeScript
- **Price Data**: Polygon.io API integration
- **Database**: SQLite (embedded)

## Quick Start

### Backend

1. **Navigate to backend:**
   ```bash
   cd backend
   ```

2. **Set Polygon API Key:**
   ```bash
   export POLYGON_API_KEY=your_api_key_here
   ```
   Or create a `.env` file:
   ```bash
   echo "POLYGON_API_KEY=your_api_key_here" > .env
   ```

3. **Build and run:**
   ```bash
   mvn clean install
   mvn exec:java -Dexec.mainClass="com.example.investmenttracker.InvestmentTrackerApplication"
   ```

   Backend runs on `http://localhost:8080`

4. **Run tests:**
   ```bash
   mvn test
   ```

### Frontend

1. **Navigate to frontend:**
   ```bash
   cd frontend
   ```

2. **Install dependencies:**
   ```bash
   npm install
   ```

3. **Start development server:**
   ```bash
   npm start
   ```

   Frontend runs on `http://localhost:3000`

4. **Run tests:**
   ```bash
   npm test
   ```

## API Endpoints

- `GET /health` - Health check
- `GET /api/positions` - Get all positions
- `GET /api/positions/{id}` - Get position by ID
- `GET /api/positions/type/{type}` - Get positions by type
- `POST /api/positions` - Create position
- `PUT /api/positions/{id}` - Update position
- `DELETE /api/positions/{id}` - Delete position
- `GET /api/prices/{symbol}` - Get current price from Polygon.io

## Features

- ✅ Position CRUD operations
- ✅ Real-time price fetching from Polygon.io
- ✅ Portfolio calculations (gain/loss, allocation)
- ✅ Dashboard with summary cards and pie chart
- ✅ Positions table with filtering
- ✅ Dark theme UI matching design

## Development

### Backend Structure
```
backend/
├── src/main/java/com/example/investmenttracker/
│   ├── api/          # REST API controllers and servlets
│   ├── position/     # Domain models and services
│   ├── polygon/      # Polygon.io integration
│   └── Database.java # SQLite connection
└── src/test/         # Unit tests
```

### Frontend Structure
```
frontend/
├── src/
│   ├── components/   # React components
│   ├── hooks/        # Custom hooks for data
│   ├── services/     # API client
│   └── types/        # TypeScript types
```

## Environment Variables

### Backend
- `POLYGON_API_KEY` - Your Polygon.io API key (required for price data)

### Frontend
- `REACT_APP_API_URL` - Backend API URL (defaults to `http://localhost:8080`)

## License

MIT

