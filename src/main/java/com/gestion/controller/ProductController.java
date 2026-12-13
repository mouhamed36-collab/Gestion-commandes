package com.gestion.controller;

import com.gestion.model.Product;
import com.gestion.service.ProductService;
import com.gestion.util.JsonUtil;
import com.gestion.util.ResponseUtil;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.sql.SQLException;

public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    public void handle(HttpExchange exchange, Long id) throws IOException, SQLException {
        if (id == null) {
            ControllerSupport.requireMethod(exchange, "GET", "POST");
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                ResponseUtil.send(exchange, 200, "Liste des produits récupérée.", productService.findAll());
            } else {
                Product product = productService.create(JsonUtil.read(exchange, Product.class));
                ResponseUtil.send(exchange, 201, "Produit créé avec succès.", product);
            }
            return;
        }

        ControllerSupport.requireMethod(exchange, "GET", "PUT", "DELETE");
        switch (exchange.getRequestMethod().toUpperCase()) {
            case "GET" -> ResponseUtil.send(exchange, 200, "Produit récupéré.", productService.findById(id));
            case "PUT" -> ResponseUtil.send(exchange, 200, "Produit modifié avec succès.",
                    productService.update(id, JsonUtil.read(exchange, Product.class)));
            case "DELETE" -> {
                productService.delete(id);
                ResponseUtil.sendNoContent(exchange);
            }
            default -> throw new IllegalStateException("Méthode déjà contrôlée.");
        }
    }
}