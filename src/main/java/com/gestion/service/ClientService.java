package com.gestion.service;

import com.gestion.dao.ClientDAO;
import com.gestion.model.Client;
import com.gestion.util.ApiException;

import java.sql.SQLException;
import java.util.List;

public class ClientService {
    private final ClientDAO clientDAO;

    public ClientService(ClientDAO clientDAO) {
        this.clientDAO = clientDAO;
    }

    public List<Client> findAll() throws SQLException {
        return clientDAO.findAll();
    }

    public Client findById(long id) throws SQLException {
        return clientDAO.findById(id).orElseThrow(() -> ApiException.notFound("Client introuvable."));
    }

    public Client create(Client client) throws SQLException {
        validate(client);
        if (clientDAO.findByEmail(client.getEmail()).isPresent()) {
            throw ApiException.conflict("Cette adresse email est déjà utilisée.");
        }
        return clientDAO.create(client);
    }

    public Client update(long id, Client client) throws SQLException {
        validate(client);
        Client existing = findById(id);
        clientDAO.findByEmail(client.getEmail()).filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> { throw ApiException.conflict("Cette adresse email est déjà utilisée."); });
        clientDAO.update(id, client);
        client.setId(id);
        return client;
    }

    public void delete(long id) throws SQLException {
        findById(id);
        if (!clientDAO.delete(id)) {
            throw ApiException.notFound("Client introuvable.");
        }
    }

    private void validate(Client client) {
        if (client == null) {
            throw ApiException.badRequest("Le corps JSON est obligatoire.");
        }
        client.setFirstname(Validation.requiredText(client.getFirstname(), "firstname", 100));
        client.setLastname(Validation.requiredText(client.getLastname(), "lastname", 100));
        client.setEmail(Validation.email(client.getEmail()));
    }
}