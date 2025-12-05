package com.example.investmenttracker.position;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PositionRepository {
    private final Connection connection;

    public PositionRepository(Connection connection) {
        this.connection = connection;
        initTable();
    }

    private void initTable() {
        String sql = """
            CREATE TABLE IF NOT EXISTS positions (
                id TEXT PRIMARY KEY,
                symbol TEXT NOT NULL,
                name TEXT NOT NULL,
                type TEXT NOT NULL,
                quantity REAL NOT NULL,
                purchase_price REAL NOT NULL,
                purchase_currency TEXT NOT NULL
            )
        """;
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize positions table", e);
        }
    }

    public Position save(Position position) {
        String sql = """
            INSERT OR REPLACE INTO positions (id, symbol, name, type, quantity, purchase_price, purchase_currency)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, position.getId());
            stmt.setString(2, position.getSymbol());
            stmt.setString(3, position.getName());
            stmt.setString(4, position.getType().name());
            stmt.setBigDecimal(5, position.getQuantity());
            stmt.setBigDecimal(6, position.getPurchasePrice());
            stmt.setString(7, position.getPurchaseCurrency());
            stmt.executeUpdate();
            return position;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save position", e);
        }
    }

    public Optional<Position> findById(String id) {
        String sql = "SELECT * FROM positions WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find position by id", e);
        }
        return Optional.empty();
    }

    public List<Position> findAll() {
        String sql = "SELECT * FROM positions ORDER BY symbol";
        List<Position> positions = new ArrayList<>();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                positions.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find all positions", e);
        }
        return positions;
    }

    public List<Position> findByType(PositionType type) {
        String sql = "SELECT * FROM positions WHERE type = ? ORDER BY symbol";
        List<Position> positions = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, type.name());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    positions.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find positions by type", e);
        }
        return positions;
    }

    public Optional<Position> findBySymbol(String symbol) {
        String sql = "SELECT * FROM positions WHERE symbol = ? LIMIT 1";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, symbol);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find position by symbol", e);
        }
        return Optional.empty();
    }

    public void deleteById(String id) {
        String sql = "DELETE FROM positions WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete position", e);
        }
    }

    private Position mapRow(ResultSet rs) throws SQLException {
        return new Position(
                rs.getString("id"),
                rs.getString("symbol"),
                rs.getString("name"),
                PositionType.valueOf(rs.getString("type")),
                rs.getBigDecimal("quantity"),
                rs.getBigDecimal("purchase_price"),
                rs.getString("purchase_currency")
        );
    }
}
