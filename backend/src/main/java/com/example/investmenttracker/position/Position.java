package com.example.investmenttracker.position;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class Position {
    private String id;
    private String symbol;
    private String name;
    private PositionType type;
    private BigDecimal quantity;
    private BigDecimal purchasePrice;
    private String purchaseCurrency;

    public Position() {
        this.id = UUID.randomUUID().toString();
    }

    public Position(String id, String symbol, String name, PositionType type, 
                   BigDecimal quantity, BigDecimal purchasePrice, String purchaseCurrency) {
        this.id = id != null ? id : UUID.randomUUID().toString();
        this.symbol = symbol;
        this.name = name;
        this.type = type;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
        this.purchaseCurrency = purchaseCurrency;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public PositionType getType() {
        return type;
    }

    public void setType(PositionType type) {
        this.type = type;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public String getPurchaseCurrency() {
        return purchaseCurrency;
    }

    public void setPurchaseCurrency(String purchaseCurrency) {
        this.purchaseCurrency = purchaseCurrency;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position position)) return false;
        return Objects.equals(id, position.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Position{" +
                "id='" + id + '\'' +
                ", symbol='" + symbol + '\'' +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", quantity=" + quantity +
                ", purchasePrice=" + purchasePrice +
                ", purchaseCurrency='" + purchaseCurrency + '\'' +
                '}';
    }
}

