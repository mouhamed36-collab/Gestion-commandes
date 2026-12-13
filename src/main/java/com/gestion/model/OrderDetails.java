package com.gestion.model;

import java.math.BigDecimal;

public class OrderDetails {
    private Long id;
    private BigDecimal price;
    private int quantity;
    private Long orderId;
    private Long productId;

    public OrderDetails() {
    }

    public OrderDetails(Long id, BigDecimal price, int quantity, Long orderId, Long productId) {
        this.id = id;
        this.price = price;
        this.quantity = quantity;
        this.orderId = orderId;
        this.productId = productId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
}