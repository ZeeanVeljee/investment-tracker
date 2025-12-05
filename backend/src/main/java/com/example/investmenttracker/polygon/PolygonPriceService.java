package com.example.investmenttracker.polygon;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;

public class PolygonPriceService {
    private static final String BASE_URL = "https://api.polygon.io";
    private final String apiKey;
    private final OkHttpClient httpClient;

    public PolygonPriceService(String apiKey, OkHttpClient httpClient) {
        this.apiKey = apiKey;
        this.httpClient = httpClient;
    }

    /**
     * Gets the previous day's closing price for a symbol.
     * 
     * Polygon.io API endpoint: GET /v2/aggs/ticker/{ticker}/prev
     * Query params: adjusted=true, apikey={apiKey}
     * Response format: { "results": [{ "c": close_price, ... }] }
     * 
     * @param symbol The ticker symbol (e.g., "AAPL", "BTC-USD")
     * @return Optional containing the closing price, or empty if not found/error
     */
    public Optional<BigDecimal> getCurrentPrice(String symbol) {
        // Polygon.io uses 'apikey' (lowercase) as query parameter
        String url = String.format("%s/v2/aggs/ticker/%s/prev?adjusted=true&apikey=%s",
                BASE_URL, symbol, apiKey);

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                // Log error for debugging (in production, use proper logging)
                System.err.println("Polygon API error: " + response.code() + " for symbol: " + symbol);
                return Optional.empty();
            }

            String responseBody = response.body() != null ? response.body().string() : null;
            if (responseBody == null) {
                return Optional.empty();
            }

            JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
            
            // Check for API errors in response
            if (json.has("status") && !json.get("status").getAsString().equals("OK")) {
                System.err.println("Polygon API returned error status: " + json.get("status"));
                return Optional.empty();
            }
            
            // Extract close price from results array
            if (json.has("results") && json.getAsJsonArray("results").size() > 0) {
                JsonObject result = json.getAsJsonArray("results").get(0).getAsJsonObject();
                if (result.has("c")) { // 'c' is the close price field
                    return Optional.of(result.get("c").getAsBigDecimal());
                }
            }
            return Optional.empty();
        } catch (IOException e) {
            System.err.println("Error calling Polygon API: " + e.getMessage());
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Unexpected error parsing Polygon API response: " + e.getMessage());
            return Optional.empty();
        }
    }
}

