package com.gestion.dao;

import com.gestion.config.DatabaseConnection;
import com.gestion.model.OrderDetails;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderDetailsDAO {
    private static final String COLUMNS = "id, price, quantity, order_id, product_id";

    public OrderDetails create(Connection connection, OrderDetails details) throws SQLException {
        String sql = "INSERT INTO order_details (price, quantity, order_id, product_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, details.getPrice());
            statement.setInt(2, details.getQuantity());
            statement.setLong(3, details.getOrderId());
            statement.setLong(4, details.getProductId());
            statement.executeUpdate();
            try (Statement keyStatement = connection.createStatement();
                 ResultSet keys = keyStatement.executeQuery("SELECT last_insert_rowid()")) {
                if (!keys.next()) {
                    throw new SQLException("Impossible de récupérer l'identifiant du détail créé.");
                }
                details.setId(keys.getLong(1));
            }
            return details;
        }
    }

    public List<OrderDetails> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM order_details ORDER BY id";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            List<OrderDetails> details = new ArrayList<>();
            while (results.next()) {
                details.add(map(results));
            }
            return details;
        }
    }

    public Optional<OrderDetails> findById(long id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return findById(connection, id);
        }
    }

    public Optional<OrderDetails> findById(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT " + COLUMNS + " FROM order_details WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? Optional.of(map(results)) : Optional.empty();
            }
        }
    }

    public List<OrderDetails> findByOrderId(Connection connection, long orderId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT " + COLUMNS + " FROM order_details WHERE order_id = ? ORDER BY id")) {
            statement.setLong(1, orderId);
            try (ResultSet results = statement.executeQuery()) {
                List<OrderDetails> details = new ArrayList<>();
                while (results.next()) {
                    details.add(map(results));
                }
                return details;
            }
        }
    }

    public List<OrderDetails> findByOrderId(long orderId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return findByOrderId(connection, orderId);
        }
    }

    public boolean update(Connection connection, long id, OrderDetails details) throws SQLException {
        String sql = "UPDATE order_details SET price = ?, quantity = ?, order_id = ?, product_id = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, details.getPrice());
            statement.setInt(2, details.getQuantity());
            statement.setLong(3, details.getOrderId());
            statement.setLong(4, details.getProductId());
            statement.setLong(5, id);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM order_details WHERE id = ?")) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(long id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return delete(connection, id);
        }
    }

    private OrderDetails map(ResultSet results) throws SQLException {
        return new OrderDetails(results.getLong("id"), results.getBigDecimal("price"),
                results.getInt("quantity"), results.getLong("order_id"), results.getLong("product_id"));
    }
}