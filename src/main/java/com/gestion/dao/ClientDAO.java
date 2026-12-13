package com.gestion.dao;

import com.gestion.config.DatabaseConnection;
import com.gestion.model.Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientDAO {
    private static final String COLUMNS = "id, firstname, lastname, email";

    public Client create(Client client) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return create(connection, client);
        }
    }

    public Client create(Connection connection, Client client) throws SQLException {
        String sql = "INSERT INTO client (firstname, lastname, email) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, client.getFirstname());
            statement.setString(2, client.getLastname());
            statement.setString(3, client.getEmail());
            statement.executeUpdate();
            try (Statement keyStatement = connection.createStatement();
                 ResultSet keys = keyStatement.executeQuery("SELECT last_insert_rowid()")) {
                if (!keys.next()) {
                    throw new SQLException("Impossible de récupérer l'identifiant du client créé.");
                }
                client.setId(keys.getLong(1));
            }
            return client;
        }
    }

    public List<Client> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM client ORDER BY id";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            List<Client> clients = new ArrayList<>();
            while (results.next()) {
                clients.add(map(results));
            }
            return clients;
        }
    }

    public Optional<Client> findById(long id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return findById(connection, id);
        }
    }

    public Optional<Client> findById(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT " + COLUMNS + " FROM client WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? Optional.of(map(results)) : Optional.empty();
            }
        }
    }

    public Optional<Client> findByEmail(String email) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT " + COLUMNS + " FROM client WHERE email = ?")) {
            statement.setString(1, email);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? Optional.of(map(results)) : Optional.empty();
            }
        }
    }

    public boolean update(long id, Client client) throws SQLException {
        String sql = "UPDATE client SET firstname = ?, lastname = ?, email = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, client.getFirstname());
            statement.setString(2, client.getLastname());
            statement.setString(3, client.getEmail());
            statement.setLong(4, id);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(long id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM client WHERE id = ?")) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    private Client map(ResultSet results) throws SQLException {
        return new Client(results.getLong("id"), results.getString("firstname"),
                results.getString("lastname"), results.getString("email"));
    }
}