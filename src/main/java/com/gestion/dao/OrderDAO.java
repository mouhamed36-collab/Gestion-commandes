package com.gestion.dao;

import com.gestion.config.DatabaseConnection;
import com.gestion.model.Order;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderDAO {
    private static final String COLUMNS = "id, order_date, quantity, total_price, client_id";

    public Order create(Connection connection, Order order) throws SQLException {
        String sql = "INSERT INTO orders (order_date, quantity, total_price, client_id) VALUES (?, 0, 0.00, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(order.getOrderDate()));
            statement.setLong(2, order.getClientId());
            statement.executeUpdate();
            try (Statement keyStatement = connection.createStatement();
                 ResultSet keys = keyStatement.executeQuery("SELECT last_insert_rowid()")) {
                if (!keys.next()) {
                    throw new SQLException("Impossible de récupérer l'identifiant de la commande créée.");
                }
                order.setId(keys.getLong(1));
            }
            return order;
        }
    }

    public List<Order> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM orders ORDER BY id";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            List<Order> orders = new ArrayList<>();
            while (results.next()) {
                orders.add(map(results));
            }
            return orders;
        }
    }

    public Optional<Order> findById(long id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return findById(connection, id);
        }
    }

    public Optional<Order> findById(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT " + COLUMNS + " FROM orders WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? Optional.of(map(results)) : Optional.empty();
            }
        }
    }

    public boolean update(long id, Order order) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return update(connection, id, order);
        }
    }

    public boolean update(Connection connection, long id, Order order) throws SQLException {
        String sql = "UPDATE orders SET order_date = ?, client_id = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(order.getOrderDate()));
            statement.setLong(2, order.getClientId());
            statement.setLong(3, id);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(long id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM orders WHERE id = ?")) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM orders WHERE id = ?")) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    public void recalculateTotals(Connection connection, long orderId) throws SQLException {
        String sql = "UPDATE orders SET quantity = "
                + "(SELECT COALESCE(SUM(quantity), 0) FROM order_details WHERE order_id = ?), "
                + "total_price = (SELECT ROUND(COALESCE(SUM(price * quantity), 0.00), 2) "
                + "FROM order_details WHERE order_id = ?) WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderId);
            statement.setLong(2, orderId);
            statement.setLong(3, orderId);
            statement.executeUpdate();
        }
    }

    private Order map(ResultSet results) throws SQLException {
        return new Order(results.getLong("id"), results.getDate("order_date").toLocalDate(),
                results.getInt("quantity"), results.getBigDecimal("total_price"), results.getLong("client_id"));
    }
}