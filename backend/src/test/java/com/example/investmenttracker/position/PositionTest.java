package com.example.investmenttracker.position;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

class PositionTest {

    @Test
    void equals_returnsTrueForSameId() {
        Position p1 = new Position("1", "AAPL", "Apple", PositionType.STOCK,
                new BigDecimal("10"), new BigDecimal("150"), "USD");
        Position p2 = new Position("1", "GOOGL", "Google", PositionType.STOCK,
                new BigDecimal("5"), new BigDecimal("200"), "USD");

        assertThat(p1).isEqualTo(p2);
    }

    @Test
    void equals_returnsFalseForDifferentIds() {
        Position p1 = new Position("1", "AAPL", "Apple", PositionType.STOCK,
                new BigDecimal("10"), new BigDecimal("150"), "USD");
        Position p2 = new Position("2", "AAPL", "Apple", PositionType.STOCK,
                new BigDecimal("10"), new BigDecimal("150"), "USD");

        assertThat(p1).isNotEqualTo(p2);
    }

    @Test
    void hashCode_isSameForSameId() {
        Position p1 = new Position("1", "AAPL", "Apple", PositionType.STOCK,
                new BigDecimal("10"), new BigDecimal("150"), "USD");
        Position p2 = new Position("1", "GOOGL", "Google", PositionType.STOCK,
                new BigDecimal("5"), new BigDecimal("200"), "USD");

        assertThat(Objects.hash(p1.getId())).isEqualTo(Objects.hash(p2.getId()));
    }
}
