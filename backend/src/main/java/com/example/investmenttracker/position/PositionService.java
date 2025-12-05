package com.example.investmenttracker.position;

import java.util.List;
import java.util.Optional;

public class PositionService {
    private final PositionRepository repository;

    public PositionService(PositionRepository repository) {
        this.repository = repository;
    }

    public Position createPosition(String symbol, String name, PositionType type,
                                   java.math.BigDecimal quantity, java.math.BigDecimal purchasePrice,
                                   String purchaseCurrency) {
        // Check if a position with the same symbol already exists
        Optional<Position> existingPosition = repository.findBySymbol(symbol);
        
        if (existingPosition.isPresent()) {
            // Merge with existing position: calculate weighted average purchase price
            Position existing = existingPosition.get();
            java.math.BigDecimal existingQuantity = existing.getQuantity();
            java.math.BigDecimal existingPrice = existing.getPurchasePrice();
            java.math.BigDecimal newQuantity = quantity;
            java.math.BigDecimal newPrice = purchasePrice;
            
            // Calculate total cost for existing position
            java.math.BigDecimal existingTotalCost = existingQuantity.multiply(existingPrice);
            
            // Calculate total cost for new position
            java.math.BigDecimal newTotalCost = newQuantity.multiply(newPrice);
            
            // Calculate combined quantity
            java.math.BigDecimal combinedQuantity = existingQuantity.add(newQuantity);
            
            // Calculate weighted average purchase price
            java.math.BigDecimal totalCost = existingTotalCost.add(newTotalCost);
            java.math.BigDecimal averagePrice = totalCost.divide(combinedQuantity, 2, java.math.RoundingMode.HALF_UP);
            
            // Update existing position with merged values
            existing.setQuantity(combinedQuantity);
            existing.setPurchasePrice(averagePrice);
            // Keep the existing name and type (assuming they match)
            if (name != null && !name.isEmpty()) {
                existing.setName(name);
            }
            return repository.save(existing);
        } else {
            // Create new position
            Position position = new Position();
            position.setSymbol(symbol);
            position.setName(name);
            position.setType(type);
            position.setQuantity(quantity);
            position.setPurchasePrice(purchasePrice);
            position.setPurchaseCurrency(purchaseCurrency);
            return repository.save(position);
        }
    }

    public Optional<Position> getPosition(String id) {
        return repository.findById(id);
    }

    public List<Position> getAllPositions() {
        return repository.findAll();
    }

    public List<Position> getPositionsByType(PositionType type) {
        return repository.findByType(type);
    }

    public Position updatePosition(String id, String symbol, String name, PositionType type,
                                   java.math.BigDecimal quantity, java.math.BigDecimal purchasePrice,
                                   String purchaseCurrency) {
        Position position = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Position not found: " + id));
        position.setSymbol(symbol);
        position.setName(name);
        position.setType(type);
        position.setQuantity(quantity);
        position.setPurchasePrice(purchasePrice);
        position.setPurchaseCurrency(purchaseCurrency);
        return repository.save(position);
    }

    public void deletePosition(String id) {
        if (!repository.findById(id).isPresent()) {
            throw new IllegalArgumentException("Position not found: " + id);
        }
        repository.deleteById(id);
    }
}

