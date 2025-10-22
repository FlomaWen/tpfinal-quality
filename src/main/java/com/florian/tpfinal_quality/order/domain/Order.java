package com.florian.tpfinal_quality.order.domain;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Order {
    private final Long id;
    private final LocalDateTime createdAt;
    private OrderStatus status;
    private final List<OrderLine> lines;
    private LocalDateTime paidAt;
    private LocalDateTime canceledAt;
    private LocalDateTime shippedAt;
    @Builder
    public Order(Long id, LocalDateTime createdAt, OrderStatus status, List<OrderLine> lines,
                 LocalDateTime paidAt, LocalDateTime canceledAt, LocalDateTime shippedAt) {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("at least 1 product required");
        }
        if (lines.size() > 5) {
            throw new IllegalArgumentException("max 5 products allowed");
        }

        this.id = id;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.status = status != null ? status : OrderStatus.CART;
        this.lines = new ArrayList<>(lines);
        this.paidAt = paidAt;
        this.canceledAt = canceledAt;
        this.shippedAt = shippedAt;
    }

    public BigDecimal getTotalPrice() {
        return lines.stream()
                .map(OrderLine::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void addOrIncrementLine(OrderLine newLine) {
        if (this.status != OrderStatus.CART) {
            throw new IllegalStateException("Cannot modify order that is not in CART status");
        }
        if (lines.size() >= 5) {
            throw new IllegalArgumentException("max 5 products allowed");
        }

        // Chercher si le produit existe déjà
        OrderLine existingLine = lines.stream()
                .filter(line -> line.getProductId().equals(newLine.getProductId()))
                .findFirst()
                .orElse(null);

        if (existingLine != null) {
            // Incrémenter la quantité
            existingLine.incrementQuantity(newLine.getQuantity());
        } else {
            // Ajouter nouvelle ligne
            lines.add(newLine);
        }
    }

    public void pay() {
        if (this.status != OrderStatus.CART) {
            throw new IllegalStateException("Only CART orders can be paid");
        }
        this.status = OrderStatus.PAID;
        this.paidAt = LocalDateTime.now();
    }

    public void cancel() {
        if (this.status != OrderStatus.CART) {
            throw new IllegalStateException("Only CART orders can be canceled");
        }
        this.status = OrderStatus.CANCELED;
        this.canceledAt = LocalDateTime.now();
    }

    public void ship() {
        if (this.status != OrderStatus.PAID) {
            throw new IllegalStateException("Only PAID orders can be shipped");
        }
        this.status = OrderStatus.SHIPPED;
        this.shippedAt = LocalDateTime.now();
    }
}
