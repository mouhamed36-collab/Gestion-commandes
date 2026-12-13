package com.gestion.dao;

import com.gestion.config.DatabaseConnection;
import com.gestion.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductDAO {
    private static final String COLUMNS = "id, name, price";

    public Product create(Product product) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return create(connection, product);
        }
    }

    public Product create(Connection connection, Product product) throws SQLException {
        String sql = "INSERT INTO product (name, price) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, product.getName());
            statement.setBigDecimal(2, product.getPrice());
            statement.executeUpdate();
            try (Statement keyStatement = connection.createStatement();
                 ResultSet keys = keyStatement.executeQuery("SELECT last_insert_rowid()")) {
                if (!keys.next()) {
                    throw new SQLException("Impossible de récupérer l'identifiant du produit créé.");
                }
                product.setId(keys.getLong(1));
            }
            return product;
        }
    }

    public List<Product> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM product ORDER BY id";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            List<Product> products = new ArrayList<>();
            while (results.next()) {
                products.add(map(results));
            }
            return products;
        }
    }

    public Optional<Product> findById(long id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return findById(connection, id);
        }
    }

    public Optional<Product> findById(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT " + COLUMNS + " FROM product WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? Optional.of(map(results)) : Optional.empty();
            }
        }
    }

    public boolean update(long id, Product product) throws SQLException {
        String sql = "UPDATE product SET name = ?, price = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, product.getName());
            statement.setBigDecimal(2, product.getPrice());
            statement.setLong(3, id);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(long id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM product WHERE id = ?")) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    private Product map(ResultSet results) throws SQLException {
        return new Product(results.getLong("id"), results.getString("name"), results.getBigDecimal("price"));
    }
}