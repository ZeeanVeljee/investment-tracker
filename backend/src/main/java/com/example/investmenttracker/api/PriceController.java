package com.example.investmenttracker.api;

import com.example.investmenttracker.polygon.PolygonPriceService;
import com.google.gson.JsonObject;

import java.math.BigDecimal;
import java.util.Optional;

public class PriceController {
    private final PolygonPriceService priceService;

    public PriceController(PolygonPriceService priceService) {
        this.priceService = priceService;
    }

    public String getPrice(String symbol) {
        Optional<BigDecimal> price = priceService.getCurrentPrice(symbol);
        
        JsonObject response = new JsonObject();
        if (price.isPresent()) {
            response.addProperty("symbol", symbol);
            response.addProperty("price", price.get());
            response.addProperty("status", 200);
            return response.toString();
        } else {
            response.addProperty("error", "Price not found for symbol: " + symbol);
            response.addProperty("status", 404);
            return response.toString();
        }
    }
}

