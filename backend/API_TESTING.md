# Backend API Testing with curl

## Prerequisites

1. Start the backend server:
   ```bash
   cd backend
   mvn exec:java -Dexec.mainClass="com.example.investmenttracker.InvestmentTrackerApplication"
   ```

   Server runs on `http://localhost:8080`

## Health Check

```bash
curl http://localhost:8080/health
```

Expected response:
```json
{"status":"ok"}
```

## Position APIs

### Get All Positions

```bash
curl http://localhost:8080/api/positions
```

### Get Position by ID

```bash
curl http://localhost:8080/api/positions/{id}
```

Example:
```bash
curl http://localhost:8080/api/positions/123e4567-e89b-12d3-a456-426614174000
```

### Get Positions by Type

```bash
curl http://localhost:8080/api/positions/type/STOCK
curl http://localhost:8080/api/positions/type/CRYPTO
curl http://localhost:8080/api/positions/type/COMMODITY
curl http://localhost:8080/api/positions/type/CASH
```

### Create Position

```bash
curl -X POST http://localhost:8080/api/positions \
  -H "Content-Type: application/json" \
  -d '{
    "symbol": "AAPL",
    "name": "Apple Inc.",
    "type": "STOCK",
    "quantity": 10,
    "purchasePrice": 150.00,
    "purchaseCurrency": "USD"
  }'
```

### Update Position

```bash
curl -X PUT http://localhost:8080/api/positions/{id} \
  -H "Content-Type: application/json" \
  -d '{
    "symbol": "AAPL",
    "name": "Apple Inc.",
    "type": "STOCK",
    "quantity": 20,
    "purchasePrice": 150.00,
    "purchaseCurrency": "USD"
  }'
```

### Delete Position

```bash
curl -X DELETE http://localhost:8080/api/positions/{id}
```

## Price API

### Get Current Price

```bash
curl http://localhost:8080/api/prices/AAPL
curl http://localhost:8080/api/prices/BTC
curl http://localhost:8080/api/prices/MSFT
```

Expected response:
```json
{
  "symbol": "AAPL",
  "price": 185.78,
  "status": 200
}
```

## Example Workflow

1. **Create a position:**
   ```bash
   curl -X POST http://localhost:8080/api/positions \
     -H "Content-Type: application/json" \
     -d '{
       "symbol": "AAPL",
       "name": "Apple Inc.",
       "type": "STOCK",
       "quantity": 50,
       "purchasePrice": 150.00,
       "purchaseCurrency": "USD"
     }'
   ```
   
   Save the returned `id` from the response.

2. **Get all positions:**
   ```bash
   curl http://localhost:8080/api/positions
   ```

3. **Get price for the symbol:**
   ```bash
   curl http://localhost:8080/api/prices/AAPL
   ```

4. **Update the position:**
   ```bash
   curl -X PUT http://localhost:8080/api/positions/{id} \
     -H "Content-Type: application/json" \
     -d '{
       "symbol": "AAPL",
       "name": "Apple Inc.",
       "type": "STOCK",
       "quantity": 75,
       "purchasePrice": 150.00,
       "purchaseCurrency": "USD"
     }'
   ```

5. **Delete the position:**
   ```bash
   curl -X DELETE http://localhost:8080/api/positions/{id}
   ```

## Pretty Print JSON (Optional)

For better readability, pipe to `jq` if installed:
```bash
curl http://localhost:8080/api/positions | jq
```

Or use Python:
```bash
curl http://localhost:8080/api/positions | python -m json.tool
```

