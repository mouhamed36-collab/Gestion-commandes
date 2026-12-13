package com.gestion.router;

import com.gestion.controller.ClientController;
import com.gestion.controller.OrderController;
import com.gestion.controller.OrderDetailsController;
import com.gestion.controller.ProductController;
import com.gestion.util.ApiException;
import com.gestion.util.ResponseUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class Router implements HttpHandler {
    @FunctionalInterface
    private interface RouteHandler {
        void handle(HttpExchange exchange, Long id) throws Exception;
    }

    private final Map<String, RouteHandler> routes = new HashMap<>();

    public Router(ClientController clients, ProductController products,
                  OrderController orders, OrderDetailsController orderDetails) {
        routes.put("clients", clients::handle);
        routes.put("products", products::handle);
        routes.put("orders", orders::handle);
        routes.put("order-details", orderDetails::handle);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            dispatch(exchange);
        } catch (ApiException exception) {
            ResponseUtil.send(exchange, exception.getStatusCode(), exception.getMessage(), null);
        } catch (SQLException exception) {
            if (isConstraintViolation(exception)) {
                ResponseUtil.send(exchange, 409, "L’opération entre en conflit avec une contrainte de données.", null);
            } else {
                ResponseUtil.send(exchange, 500, "Une erreur interne est survenue.", null);
            }
        } catch (Exception exception) {
            ResponseUtil.send(exchange, 500, "Une erreur interne est survenue.", null);
        } finally {
            exchange.close();
        }
    }

    private boolean isConstraintViolation(SQLException exception) {
        for (SQLException current = exception; current != null; current = current.getNextException()) {
            String sqlState = current.getSQLState();
            if ((sqlState != null && sqlState.startsWith("23"))
                    || (current.getErrorCode() & 0xFF) == 19) {
                return true;
            }
        }
        return false;
    }

    private void dispatch(HttpExchange exchange) throws Exception {
        String path = exchange.getRequestURI().getPath();
        if (path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        if (!path.startsWith("/api/")) {
            notFound();
        }

        String[] segments = path.substring("/api/".length()).split("/");
        if (segments.length < 1 || segments.length > 2 || segments[0].isBlank()) {
            notFound();
        }
        RouteHandler route = routes.get(segments[0]);
        if (route == null) {
            notFound();
        }

        Long id = null;
        if (segments.length == 2) {
            try {
                id = Long.parseLong(segments[1]);
            } catch (NumberFormatException exception) {
                throw ApiException.badRequest("L’identifiant doit être un entier positif.");
            }
            if (id <= 0) {
                throw ApiException.badRequest("L’identifiant doit être un entier positif.");
            }
        }
        route.handle(exchange, id);
    }

    private void notFound() {
        throw ApiException.notFound("La route demandée est introuvable.");
    }
}