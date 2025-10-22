package com.florian.tpfinal_quality.order.domain;

import com.florian.tpfinal_quality.order.api.dto.CreateOrderRequest;
import com.florian.tpfinal_quality.order.api.dto.OrderLineRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderFakes {
    public static OrderLine createOrderLine(long productId, int quantity, BigDecimal unitPrice) {
        return OrderLine.builder()
                .productId(productId)
                .quantity(quantity)
                .unitPrice(unitPrice)
                .build();
    }

    public static Order createOrder(List<OrderLine> lines, OrderStatus status, LocalDateTime createdAt) {
        return Order.builder()
                .id(1L)
                .status(status)
                .lines(lines)
                .createdAt(createdAt)
                .build();
    }

    public static Order createOrder(List<OrderLine> lines, OrderStatus status, LocalDateTime createdAt, LocalDateTime paidAt) {
        return Order.builder()
                .id(1L)
                .status(status)
                .lines(lines)
                .createdAt(createdAt)
                .paidAt(paidAt)
                .build();
    }

    public static OrderLineRequest createOrderLineRequest(long productId, int quantity) {
        return OrderLineRequest.builder()
                .productId(productId)
                .quantity(quantity)
                .build();
    }

    public static CreateOrderRequest createOrderRequest(List<OrderLineRequest> lines) {
        return CreateOrderRequest.builder()
                .lines(lines)
                .build();
    }
}