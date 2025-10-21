package com.florian.tpfinal_quality.order.domain;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class OrderLine {
    private Long id;
    private final Long productId;
    private final BigDecimal unitPrice;
    private int quantity;

    @Builder
    public OrderLine(Long id, Long productId, BigDecimal unitPrice, Integer quantity) {
        if (productId == null) {
            throw new IllegalArgumentException("productId cannot be null");
        }
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("unitPrice must be > 0");
        }
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0");
        }
        if (quantity > 2) {
            throw new IllegalArgumentException("max 2 of same product");
        }

        this.id = id;
        this.productId = productId;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public void incrementQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be > 0");
        }
        if (this.quantity + amount > 2) {
            throw new IllegalArgumentException("max 2 of same product");
        }
        this.quantity += amount;
    }

    public BigDecimal getTotalPrice() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}

