package com.gestion.service;

import com.gestion.config.JdbcTransaction;
import com.gestion.dao.OrderDAO;
import com.gestion.dao.OrderDetailsDAO;
import com.gestion.dao.ProductDAO;
import com.gestion.model.Order;
import com.gestion.model.OrderDetails;
import com.gestion.model.Product;
import com.gestion.util.ApiException;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class OrderDetailsService {
    private final OrderDetailsDAO orderDetailsDAO;
    private final OrderDAO orderDAO;
    private final ProductDAO productDAO;

    public OrderDetailsService(OrderDetailsDAO orderDetailsDAO, OrderDAO orderDAO, ProductDAO productDAO) {
        this.orderDetailsDAO = orderDetailsDAO;
        this.orderDAO = orderDAO;
        this.productDAO = productDAO;
    }

    public List<OrderDetails> findAll() throws SQLException {
        return orderDetailsDAO.findAll();
    }

    public OrderDetails findById(long id) throws SQLException {
        return orderDetailsDAO.findById(id)
                .orElseThrow(() -> ApiException.notFound("Détail de commande introuvable."));
    }

    public OrderDetails create(Long orderId, Long productId, Integer quantity) throws SQLException {
        validateInput(orderId, productId, quantity);
        return JdbcTransaction.execute(connection -> {
            Order order = orderDAO.findById(connection, orderId)
                    .orElseThrow(() -> ApiException.notFound("Commande introuvable."));
            Product product = productDAO.findById(connection, productId)
                    .orElseThrow(() -> ApiException.notFound("Produit introuvable."));
            validateTotals((long) order.getQuantity() + quantity,
                    order.getTotalPrice().add(product.getPrice().multiply(BigDecimal.valueOf(quantity))));
            OrderDetails details = new OrderDetails(null, product.getPrice(), quantity, orderId, productId);
            orderDetailsDAO.create(connection, details);
            orderDAO.recalculateTotals(connection, orderId);
            return details;
        });
    }

    public OrderDetails update(long id, Long orderId, Long productId, Integer quantity) throws SQLException {
        validateInput(orderId, productId, quantity);
        return JdbcTransaction.execute(connection -> {
            OrderDetails existing = orderDetailsDAO.findById(connection, id)
                    .orElseThrow(() -> ApiException.notFound("Détail de commande introuvable."));
            Order previousOrder = orderDAO.findById(connection, existing.getOrderId())
                    .orElseThrow(() -> ApiException.notFound("Commande introuvable."));
            Order targetOrder = existing.getOrderId().equals(orderId) ? previousOrder
                    : orderDAO.findById(connection, orderId)
                    .orElseThrow(() -> ApiException.notFound("Commande introuvable."));
            Product product = productDAO.findById(connection, productId)
                    .orElseThrow(() -> ApiException.notFound("Produit introuvable."));
            long previousOrderId = existing.getOrderId();
            BigDecimal oldAmount = existing.getPrice().multiply(BigDecimal.valueOf(existing.getQuantity()));
            BigDecimal newAmount = product.getPrice().multiply(BigDecimal.valueOf(quantity));
            if (previousOrderId == orderId) {
                validateTotals((long) previousOrder.getQuantity() - existing.getQuantity() + quantity,
                        previousOrder.getTotalPrice().subtract(oldAmount).add(newAmount));
            } else {
                validateTotals((long) previousOrder.getQuantity() - existing.getQuantity(),
                        previousOrder.getTotalPrice().subtract(oldAmount));
                validateTotals((long) targetOrder.getQuantity() + quantity,
                        targetOrder.getTotalPrice().add(newAmount));
            }
            OrderDetails updated = new OrderDetails(id, product.getPrice(), quantity, orderId, productId);
            orderDetailsDAO.update(connection, id, updated);
            orderDAO.recalculateTotals(connection, previousOrderId);
            if (previousOrderId != orderId) {
                orderDAO.recalculateTotals(connection, orderId);
            }
            return updated;
        });
    }

    public void delete(long id) throws SQLException {
        JdbcTransaction.execute(connection -> {
            OrderDetails details = orderDetailsDAO.findById(connection, id)
                    .orElseThrow(() -> ApiException.notFound("Détail de commande introuvable."));
            orderDetailsDAO.delete(connection, id);
            orderDAO.recalculateTotals(connection, details.getOrderId());
            return null;
        });
    }

    private void validateInput(Long orderId, Long productId, Integer quantity) {
        Validation.positiveId(orderId, "orderId");
        Validation.positiveId(productId, "productId");
        if (quantity == null || quantity <= 0) {
            throw ApiException.badRequest("Le champ « quantity » doit être strictement positif.");
        }
    }

    private void validateTotals(long quantity, BigDecimal totalPrice) {
        if (quantity < 0 || quantity > Integer.MAX_VALUE) {
            throw ApiException.badRequest("La quantité totale de la commande dépasse la capacité autorisée.");
        }
        Validation.nonNegativeAmount(totalPrice, "totalPrice");
    }

}