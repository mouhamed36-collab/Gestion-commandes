package com.gestion.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private Long id;
    private LocalDate orderDate;
    private int quantity;
    private BigDecimal totalPrice;
    private Long clientId;
    private List<OrderDetails> details = new ArrayList<>();

    public Order() {
    }

    public Order(Long id, LocalDate orderDate, int quantity, BigDecimal totalPrice, Long clientId) {
        this.id = id;
        this.orderDate = orderDate;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.clientId = clientId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public List<OrderDetails> getDetails() { return details; }
    public void setDetails(List<OrderDetails> details) {
        this.details = details == null ? new ArrayList<>() : details;
    }
}