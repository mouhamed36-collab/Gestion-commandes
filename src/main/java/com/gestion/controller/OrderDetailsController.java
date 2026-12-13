package com.gestion.controller;

import com.gestion.model.OrderDetails;
import com.gestion.service.OrderDetailsService;
import com.gestion.util.ApiException;
import com.gestion.util.JsonUtil;
import com.gestion.util.ResponseUtil;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.sql.SQLException;

public class OrderDetailsController {
    private final OrderDetailsService orderDetailsService;

    public OrderDetailsController(OrderDetailsService orderDetailsService) {
        this.orderDetailsService = orderDetailsService;
    }

    public void handle(HttpExchange exchange, Long id) throws IOException, SQLException {
        if (id == null) {
            ControllerSupport.requireMethod(exchange, "GET", "POST");
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                ResponseUtil.send(exchange, 200, "Liste des détails récupérée.", orderDetailsService.findAll());
            } else {
                DetailRequest request = JsonUtil.read(exchange, DetailRequest.class);
                if (request == null) {
                    throw ApiException.badRequest("Le corps JSON est obligatoire.");
                }
                OrderDetails details = orderDetailsService.create(request.orderId(), request.productId(), request.quantity());
                ResponseUtil.send(exchange, 201, "Détail créé avec succès.", details);
            }
            return;
        }

        ControllerSupport.requireMethod(exchange, "GET", "PUT", "DELETE");
        switch (exchange.getRequestMethod().toUpperCase()) {
            case "GET" -> ResponseUtil.send(exchange, 200, "Détail récupéré.", orderDetailsService.findById(id));
            case "PUT" -> {
                DetailRequest request = JsonUtil.read(exchange, DetailRequest.class);
                if (request == null) {
                    throw ApiException.badRequest("Le corps JSON est obligatoire.");
                }
                ResponseUtil.send(exchange, 200, "Détail modifié avec succès.",
                        orderDetailsService.update(id, request.orderId(), request.productId(), request.quantity()));
            }
            case "DELETE" -> {
                orderDetailsService.delete(id);
                ResponseUtil.sendNoContent(exchange);
            }
            default -> throw new IllegalStateException("Méthode déjà contrôlée.");
        }
    }

    public record DetailRequest(Long orderId, Long productId, Integer quantity) { }
}