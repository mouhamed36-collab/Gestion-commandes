package com.gestion.controller;

import com.gestion.model.Client;
import com.gestion.service.ClientService;
import com.gestion.util.JsonUtil;
import com.gestion.util.ResponseUtil;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.sql.SQLException;

public class ClientController {
    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    public void handle(HttpExchange exchange, Long id) throws IOException, SQLException {
        if (id == null) {
            ControllerSupport.requireMethod(exchange, "GET", "POST");
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                ResponseUtil.send(exchange, 200, "Liste des clients récupérée.", clientService.findAll());
            } else {
                Client client = clientService.create(JsonUtil.read(exchange, Client.class));
                ResponseUtil.send(exchange, 201, "Client créé avec succès.", client);
            }
            return;
        }

        ControllerSupport.requireMethod(exchange, "GET", "PUT", "DELETE");
        switch (exchange.getRequestMethod().toUpperCase()) {
            case "GET" -> ResponseUtil.send(exchange, 200, "Client récupéré.", clientService.findById(id));
            case "PUT" -> ResponseUtil.send(exchange, 200, "Client modifié avec succès.",
                    clientService.update(id, JsonUtil.read(exchange, Client.class)));
            case "DELETE" -> {
                clientService.delete(id);
                ResponseUtil.sendNoContent(exchange);
            }
            default -> throw new IllegalStateException("Méthode déjà contrôlée.");
        }
    }
}