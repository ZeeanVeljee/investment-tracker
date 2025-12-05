package com.example.investmenttracker.position;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PositionServiceTest {

    @Mock
    private PositionRepository repository;

    private PositionService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new PositionService(repository);
    }

    @Test
    void createPosition_savesAndReturnsPosition() {
        Position saved = new Position("1", "AAPL", "Apple Inc.", PositionType.STOCK,
                new BigDecimal("10"), new BigDecimal("150.00"), "USD");
        when(repository.save(any(Position.class))).thenReturn(saved);

        Position result = service.createPosition("AAPL", "Apple Inc.", PositionType.STOCK,
                new BigDecimal("10"), new BigDecimal("150.00"), "USD");

        assertThat(result.getSymbol()).isEqualTo("AAPL");
        assertThat(result.getType()).isEqualTo(PositionType.STOCK);
        verify(repository).save(any(Position.class));
    }

    @Test
    void getPosition_returnsPositionWhenFound() {
        Position position = new Position("1", "AAPL", "Apple Inc.", PositionType.STOCK,
                new BigDecimal("10"), new BigDecimal("150.00"), "USD");
        when(repository.findById("1")).thenReturn(Optional.of(position));

        Optional<Position> result = service.getPosition("1");

        assertThat(result).isPresent();
        assertThat(result.get().getSymbol()).isEqualTo("AAPL");
    }

    @Test
    void getPosition_returnsEmptyWhenNotFound() {
        when(repository.findById("1")).thenReturn(Optional.empty());

        Optional<Position> result = service.getPosition("1");

        assertThat(result).isEmpty();
    }

    @Test
    void getAllPositions_returnsAllPositions() {
        List<Position> positions = Arrays.asList(
                new Position("1", "AAPL", "Apple Inc.", PositionType.STOCK,
                        new BigDecimal("10"), new BigDecimal("150.00"), "USD"),
                new Position("2", "BTC", "Bitcoin", PositionType.CRYPTO,
                        new BigDecimal("0.5"), new BigDecimal("40000.00"), "USD")
        );
        when(repository.findAll()).thenReturn(positions);

        List<Position> result = service.getAllPositions();

        assertThat(result).hasSize(2);
    }

    @Test
    void getPositionsByType_returnsFilteredPositions() {
        List<Position> stocks = Arrays.asList(
                new Position("1", "AAPL", "Apple Inc.", PositionType.STOCK,
                        new BigDecimal("10"), new BigDecimal("150.00"), "USD")
        );
        when(repository.findByType(PositionType.STOCK)).thenReturn(stocks);

        List<Position> result = service.getPositionsByType(PositionType.STOCK);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getType()).isEqualTo(PositionType.STOCK);
    }

    @Test
    void updatePosition_updatesWhenFound() {
        Position existing = new Position("1", "AAPL", "Apple Inc.", PositionType.STOCK,
                new BigDecimal("10"), new BigDecimal("150.00"), "USD");
        Position updated = new Position("1", "AAPL", "Apple Inc.", PositionType.STOCK,
                new BigDecimal("20"), new BigDecimal("150.00"), "USD");
        when(repository.findById("1")).thenReturn(Optional.of(existing));
        when(repository.save(any(Position.class))).thenReturn(updated);

        Position result = service.updatePosition("1", "AAPL", "Apple Inc.", PositionType.STOCK,
                new BigDecimal("20"), new BigDecimal("150.00"), "USD");

        assertThat(result.getQuantity()).isEqualTo(new BigDecimal("20"));
        verify(repository).save(any(Position.class));
    }

    @Test
    void updatePosition_throwsWhenNotFound() {
        when(repository.findById("1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updatePosition("1", "AAPL", "Apple Inc.", PositionType.STOCK,
                new BigDecimal("10"), new BigDecimal("150.00"), "USD"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Position not found");
    }

    @Test
    void deletePosition_deletesWhenFound() {
        Position position = new Position("1", "AAPL", "Apple Inc.", PositionType.STOCK,
                new BigDecimal("10"), new BigDecimal("150.00"), "USD");
        when(repository.findById("1")).thenReturn(Optional.of(position));
        doNothing().when(repository).deleteById("1");

        service.deletePosition("1");

        verify(repository).deleteById("1");
    }

    @Test
    void deletePosition_throwsWhenNotFound() {
        when(repository.findById("1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deletePosition("1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Position not found");
    }
}
