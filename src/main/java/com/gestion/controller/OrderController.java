package com.gestion.controller;

import com.gestion.model.Order;
import com.gestion.model.OrderDetails;
import com.gestion.service.OrderService;
import com.gestion.util.ApiException;
import com.gestion.util.JsonUtil;
import com.gestion.util.ResponseUtil;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    public void handle(HttpExchange exchange, Long id) throws IOException, SQLException {
        if (id == null) {
            ControllerSupport.requireMethod(exchange, "GET", "POST");
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                ResponseUtil.send(exchange, 200, "Liste des commandes récupérée.", orderService.findAll());
            } else {
                CreateOrderRequest request = JsonUtil.read(exchange, CreateOrderRequest.class);
                if (request == null) {
                    throw ApiException.badRequest("Le corps JSON est obligatoire.");
                }
                List<OrderDetails> details = toDetails(request.details());
                Order order = orderService.create(request.orderDate(), request.clientId(), details);
                ResponseUtil.send(exchange, 201, "Commande créée avec succès.", order);
            }
            return;
        }

        ControllerSupport.requireMethod(exchange, "GET", "PUT", "DELETE");
        switch (exchange.getRequestMethod().toUpperCase()) {
            case "GET" -> ResponseUtil.send(exchange, 200, "Commande récupérée.", orderService.findById(id));
            case "PUT" -> {
                UpdateOrderRequest request = JsonUtil.read(exchange, UpdateOrderRequest.class);
                if (request == null) {
                    throw ApiException.badRequest("Le corps JSON est obligatoire.");
                }
                ResponseUtil.send(exchange, 200, "Commande modifiée avec succès.",
                        orderService.update(id, request.orderDate(), request.clientId()));
            }
            case "DELETE" -> {
                orderService.delete(id);
                ResponseUtil.sendNoContent(exchange);
            }
            default -> throw new IllegalStateException("Méthode déjà contrôlée.");
        }
    }

    private List<OrderDetails> toDetails(List<DetailRequest> requestedDetails) {
        if (requestedDetails == null) {
            return null;
        }
        List<OrderDetails> details = new ArrayList<>();
        for (DetailRequest detail : requestedDetails) {
            if (detail == null) {
                details.add(null);
            } else {
                details.add(new OrderDetails(null, null,
                        detail.quantity() == null ? 0 : detail.quantity(), null, detail.productId()));
            }
        }
        return details;
    }

    public record CreateOrderRequest(LocalDate orderDate, Long clientId, List<DetailRequest> details) { }
    public record UpdateOrderRequest(LocalDate orderDate, Long clientId) { }
    public record DetailRequest(Long productId, Integer quantity) { }
}