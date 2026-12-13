package com.gestion;

import com.gestion.config.DatabaseConnection;
import com.gestion.controller.ClientController;
import com.gestion.controller.OrderController;
import com.gestion.controller.OrderDetailsController;
import com.gestion.controller.ProductController;
import com.gestion.dao.ClientDAO;
import com.gestion.dao.OrderDAO;
import com.gestion.dao.OrderDetailsDAO;
import com.gestion.dao.ProductDAO;
import com.gestion.router.Router;
import com.gestion.service.ClientService;
import com.gestion.service.OrderDetailsService;
import com.gestion.service.OrderService;
import com.gestion.service.ProductService;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws IOException, SQLException {
        DatabaseConnection.initializeDatabase();
        int port = configuredPort();
        ClientDAO clientDAO = new ClientDAO();
        ProductDAO productDAO = new ProductDAO();
        OrderDAO orderDAO = new OrderDAO();
        OrderDetailsDAO orderDetailsDAO = new OrderDetailsDAO();

        Router router = new Router(
                new ClientController(new ClientService(clientDAO)),
                new ProductController(new ProductService(productDAO)),
                new OrderController(new OrderService(orderDAO, orderDetailsDAO, clientDAO, productDAO)),
                new OrderDetailsController(new OrderDetailsService(orderDetailsDAO, orderDAO, productDAO))
        );

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        int poolSize = Math.max(4, Math.min(16, Runtime.getRuntime().availableProcessors() * 2));
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        server.createContext("/", router);
        server.setExecutor(executor);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop(1);
            executor.shutdown();
        }, "api-shutdown"));

        server.start();
        System.out.println("API gestion-commandes démarrée sur http://localhost:" + port);
    }

    private static int configuredPort() {
        String configuredPort = System.getenv().getOrDefault("PORT", "8080");
        try {
            int port = Integer.parseInt(configuredPort);
            if (port < 1 || port > 65535) {
                throw new NumberFormatException("Port hors plage");
            }
            return port;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("La variable PORT doit être comprise entre 1 et 65535.");
        }
    }
}