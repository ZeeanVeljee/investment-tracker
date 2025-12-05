package com.example.investmenttracker.api;

import com.example.investmenttracker.position.Position;
import com.example.investmenttracker.position.PositionService;
import com.example.investmenttracker.position.PositionType;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.util.List;
import java.util.Optional;

public class PositionController {
    private final PositionService service;
    private final Gson gson;

    public PositionController(PositionService service) {
        this.service = service;
        this.gson = new Gson();
    }

    public String getAllPositions() {
        List<Position> positions = service.getAllPositions();
        return gson.toJson(positions);
    }

    public String getPosition(String id) {
        Optional<Position> position = service.getPosition(id);
        if (position.isEmpty()) {
            JsonObject error = new JsonObject();
            error.addProperty("error", "Position not found");
            error.addProperty("status", 404);
            return gson.toJson(error);
        }
        return gson.toJson(position.get());
    }

    public String getPositionsByType(String typeStr) {
        try {
            PositionType type = PositionType.valueOf(typeStr.toUpperCase());
            List<Position> positions = service.getPositionsByType(type);
            return gson.toJson(positions);
        } catch (IllegalArgumentException e) {
            JsonObject error = new JsonObject();
            error.addProperty("error", "Invalid position type: " + typeStr);
            error.addProperty("status", 400);
            return gson.toJson(error);
        }
    }

    public String createPosition(String requestBody) {
        try {
            JsonObject json = gson.fromJson(requestBody, JsonObject.class);
            Position position = service.createPosition(
                    json.get("symbol").getAsString(),
                    json.get("name").getAsString(),
                    PositionType.valueOf(json.get("type").getAsString().toUpperCase()),
                    json.get("quantity").getAsBigDecimal(),
                    json.get("purchasePrice").getAsBigDecimal(),
                    json.get("purchaseCurrency").getAsString()
            );
            return gson.toJson(position);
        } catch (Exception e) {
            JsonObject error = new JsonObject();
            error.addProperty("error", "Failed to create position: " + e.getMessage());
            error.addProperty("status", 400);
            return gson.toJson(error);
        }
    }

    public String updatePosition(String id, String requestBody) {
        try {
            JsonObject json = gson.fromJson(requestBody, JsonObject.class);
            Position position = service.updatePosition(
                    id,
                    json.get("symbol").getAsString(),
                    json.get("name").getAsString(),
                    PositionType.valueOf(json.get("type").getAsString().toUpperCase()),
                    json.get("quantity").getAsBigDecimal(),
                    json.get("purchasePrice").getAsBigDecimal(),
                    json.get("purchaseCurrency").getAsString()
            );
            return gson.toJson(position);
        } catch (IllegalArgumentException e) {
            JsonObject error = new JsonObject();
            error.addProperty("error", e.getMessage());
            error.addProperty("status", 404);
            return gson.toJson(error);
        } catch (Exception e) {
            JsonObject error = new JsonObject();
            error.addProperty("error", "Failed to update position: " + e.getMessage());
            error.addProperty("status", 400);
            return gson.toJson(error);
        }
    }

    public String deletePosition(String id) {
        try {
            service.deletePosition(id);
            JsonObject response = new JsonObject();
            response.addProperty("message", "Position deleted successfully");
            response.addProperty("status", 200);
            return gson.toJson(response);
        } catch (IllegalArgumentException e) {
            JsonObject error = new JsonObject();
            error.addProperty("error", e.getMessage());
            error.addProperty("status", 404);
            return gson.toJson(error);
        }
    }
}

