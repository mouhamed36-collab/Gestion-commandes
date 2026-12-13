package com.gestion.service;

import com.gestion.config.JdbcTransaction;
import com.gestion.dao.ClientDAO;
import com.gestion.dao.OrderDAO;
import com.gestion.dao.OrderDetailsDAO;
import com.gestion.dao.ProductDAO;
import com.gestion.model.Order;
import com.gestion.model.OrderDetails;
import com.gestion.model.Product;
import com.gestion.util.ApiException;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderService {
    private final OrderDAO orderDAO;
    private final OrderDetailsDAO orderDetailsDAO;
    private final ClientDAO clientDAO;
    private final ProductDAO productDAO;

    public OrderService(OrderDAO orderDAO, OrderDetailsDAO orderDetailsDAO,
                        ClientDAO clientDAO, ProductDAO productDAO) {
        this.orderDAO = orderDAO;
        this.orderDetailsDAO = orderDetailsDAO;
        this.clientDAO = clientDAO;
        this.productDAO = productDAO;
    }

    public List<Order> findAll() throws SQLException {
        return orderDAO.findAll();
    }

    public Order findById(long id) throws SQLException {
        Order order = orderDAO.findById(id).orElseThrow(() -> ApiException.notFound("Commande introuvable."));
        order.setDetails(orderDetailsDAO.findByOrderId(id));
        return order;
    }

    public Order create(LocalDate orderDate, Long clientId, List<OrderDetails> requestedDetails) throws SQLException {
        validateOrder(orderDate, clientId);
        if (requestedDetails == null || requestedDetails.isEmpty()) {
            throw ApiException.badRequest("Une commande doit contenir au moins un détail.");
        }

        return JdbcTransaction.execute(connection -> {
            if (clientDAO.findById(connection, clientId).isEmpty()) {
                throw ApiException.notFound("Le client indiqué est introuvable.");
            }

            Order order = new Order(null, orderDate, 0, BigDecimal.ZERO, clientId);
            orderDAO.create(connection, order);
            List<OrderDetails> savedDetails = new ArrayList<>();
            long totalQuantity = 0;
            BigDecimal totalPrice = BigDecimal.ZERO;

            for (OrderDetails requested : requestedDetails) {
                if (requested == null || requested.getQuantity() <= 0) {
                    throw ApiException.badRequest("Chaque quantité doit être strictement positive.");
                }
                long productId = Validation.positiveId(requested.getProductId(), "productId");
                Product product = productDAO.findById(connection, productId)
                        .orElseThrow(() -> ApiException.notFound("Un produit indiqué est introuvable."));
                totalQuantity += requested.getQuantity();
                totalPrice = totalPrice.add(product.getPrice().multiply(BigDecimal.valueOf(requested.getQuantity())));
                validateTotals(totalQuantity, totalPrice);

                OrderDetails detail = new OrderDetails(null, product.getPrice(), requested.getQuantity(),
                        order.getId(), productId);
                savedDetails.add(orderDetailsDAO.create(connection, detail));
            }

            orderDAO.recalculateTotals(connection, order.getId());
            order.setQuantity((int) totalQuantity);
            order.setTotalPrice(totalPrice);
            order.setDetails(savedDetails);
            return order;
        });
    }

    public Order update(long id, LocalDate orderDate, Long clientId) throws SQLException {
        validateOrder(orderDate, clientId);
        return JdbcTransaction.execute(connection -> {
            Order order = orderDAO.findById(connection, id)
                    .orElseThrow(() -> ApiException.notFound("Commande introuvable."));
            if (clientDAO.findById(connection, clientId).isEmpty()) {
                throw ApiException.notFound("Le client indiqué est introuvable.");
            }
            order.setOrderDate(orderDate);
            order.setClientId(clientId);
            orderDAO.update(connection, id, order);
            order.setDetails(orderDetailsDAO.findByOrderId(connection, id));
            return order;
        });
    }

    public void delete(long id) throws SQLException {
        JdbcTransaction.execute(connection -> {
            if (orderDAO.findById(connection, id).isEmpty()) {
                throw ApiException.notFound("Commande introuvable.");
            }
            orderDAO.delete(connection, id);
            return null;
        });
    }

    private void validateOrder(LocalDate orderDate, Long clientId) {
        if (orderDate == null) {
            throw ApiException.badRequest("Le champ « orderDate » est obligatoire (format AAAA-MM-JJ).");
        }
        Validation.positiveId(clientId, "clientId");
    }

    private void validateTotals(long quantity, BigDecimal totalPrice) {
        if (quantity > Integer.MAX_VALUE) {
            throw ApiException.badRequest("La quantité totale dépasse la capacité autorisée.");
        }
        Validation.nonNegativeAmount(totalPrice, "totalPrice");
    }
}