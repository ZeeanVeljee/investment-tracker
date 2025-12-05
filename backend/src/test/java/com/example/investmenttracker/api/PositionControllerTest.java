package com.example.investmenttracker.api;

import com.example.investmenttracker.position.Position;
import com.example.investmenttracker.position.PositionService;
import com.example.investmenttracker.position.PositionType;
import com.google.gson.Gson;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class PositionControllerTest {

    @Mock
    private PositionService service;

    private PositionController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new PositionController(service);
    }

    @Test
    void getAllPositions_returnsAllPositions() {
        List<Position> positions = Arrays.asList(
                new Position("1", "AAPL", "Apple Inc.", PositionType.STOCK,
                        new BigDecimal("10"), new BigDecimal("150.00"), "USD"),
                new Position("2", "BTC", "Bitcoin", PositionType.CRYPTO,
                        new BigDecimal("0.5"), new BigDecimal("40000.00"), "USD")
        );
        when(service.getAllPositions()).thenReturn(positions);

        String response = controller.getAllPositions();

        assertThat(response).contains("AAPL");
        assertThat(response).contains("BTC");
        verify(service).getAllPositions();
    }

    @Test
    void getPosition_returnsPositionWhenFound() {
        Position position = new Position("1", "AAPL", "Apple Inc.", PositionType.STOCK,
                new BigDecimal("10"), new BigDecimal("150.00"), "USD");
        when(service.getPosition("1")).thenReturn(Optional.of(position));

        String response = controller.getPosition("1");

        assertThat(response).contains("AAPL");
        assertThat(response).contains("Apple Inc.");
        verify(service).getPosition("1");
    }

    @Test
    void getPosition_returns404WhenNotFound() {
        when(service.getPosition("1")).thenReturn(Optional.empty());

        String response = controller.getPosition("1");

        assertThat(response).contains("404");
        assertThat(response).contains("not found");
    }

    @Test
    void createPosition_createsAndReturnsPosition() {
        Position created = new Position("1", "AAPL", "Apple Inc.", PositionType.STOCK,
                new BigDecimal("10"), new BigDecimal("150.00"), "USD");
        when(service.createPosition(eq("AAPL"), eq("Apple Inc."), eq(PositionType.STOCK),
                eq(new BigDecimal("10")), eq(new BigDecimal("150.00")), eq("USD")))
                .thenReturn(created);

        String requestBody = """
                {
                    "symbol": "AAPL",
                    "name": "Apple Inc.",
                    "type": "STOCK",
                    "quantity": 10,
                    "purchasePrice": 150.00,
                    "purchaseCurrency": "USD"
                }
                """;

        String response = controller.createPosition(requestBody);

        assertThat(response).contains("AAPL");
        verify(service).createPosition(eq("AAPL"), eq("Apple Inc."), eq(PositionType.STOCK),
                eq(new BigDecimal("10")), eq(new BigDecimal("150.00")), eq("USD"));
    }

    @Test
    void updatePosition_updatesAndReturnsPosition() {
        Position updated = new Position("1", "AAPL", "Apple Inc.", PositionType.STOCK,
                new BigDecimal("20"), new BigDecimal("150.00"), "USD");
        when(service.updatePosition(eq("1"), eq("AAPL"), eq("Apple Inc."), eq(PositionType.STOCK),
                eq(new BigDecimal("20")), eq(new BigDecimal("150.00")), eq("USD")))
                .thenReturn(updated);

        String requestBody = """
                {
                    "symbol": "AAPL",
                    "name": "Apple Inc.",
                    "type": "STOCK",
                    "quantity": 20,
                    "purchasePrice": 150.00,
                    "purchaseCurrency": "USD"
                }
                """;

        String response = controller.updatePosition("1", requestBody);

        assertThat(response).contains("AAPL");
        verify(service).updatePosition(eq("1"), eq("AAPL"), eq("Apple Inc."), eq(PositionType.STOCK),
                eq(new BigDecimal("20")), eq(new BigDecimal("150.00")), eq("USD"));
    }

    @Test
    void deletePosition_deletesPosition() {
        doNothing().when(service).deletePosition("1");

        String response = controller.deletePosition("1");

        assertThat(response).contains("deleted");
        verify(service).deletePosition("1");
    }

    @Test
    void getPositionsByType_returnsFilteredPositions() {
        List<Position> stocks = Arrays.asList(
                new Position("1", "AAPL", "Apple Inc.", PositionType.STOCK,
                        new BigDecimal("10"), new BigDecimal("150.00"), "USD")
        );
        when(service.getPositionsByType(PositionType.STOCK)).thenReturn(stocks);

        String response = controller.getPositionsByType("STOCK");

        assertThat(response).contains("AAPL");
        verify(service).getPositionsByType(PositionType.STOCK);
    }
}

