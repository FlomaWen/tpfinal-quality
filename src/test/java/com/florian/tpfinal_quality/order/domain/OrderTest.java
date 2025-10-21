package com.florian.tpfinal_quality.order.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void addOrIncrementLine_ShouldAddNewLine_WhenProductNotInOrder() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();

        OrderLine newLine = OrderLine.builder()
                .productId(1L)
                .quantity(2)
                .unitPrice(new BigDecimal("100.00"))
                .build();

        // When
        order.addOrIncrementLine(newLine);

        // Then
        assertEquals(1, order.getLines().size());
        assertEquals(2, order.getLines().get(0).getQuantity());
    }

    @Test
    void addOrIncrementLine_ShouldIncrementQuantity_WhenProductAlreadyInOrder() {
        // Given
        OrderLine existingLine = OrderLine.builder()
                .productId(1L)
                .quantity(2)
                .unitPrice(new BigDecimal("100.00"))
                .build();

        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(new ArrayList<>(List.of(existingLine)))
                .createdAt(LocalDateTime.now())
                .build();

        OrderLine newLine = OrderLine.builder()
                .productId(1L)
                .quantity(3)
                .unitPrice(new BigDecimal("100.00"))
                .build();

        // When
        order.addOrIncrementLine(newLine);

        // Then
        assertEquals(1, order.getLines().size());
        assertEquals(5, order.getLines().get(0).getQuantity());
    }

    @Test
    void addOrIncrementLine_ShouldThrowException_WhenOrderHas5Products() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(new ArrayList<>(List.of(
                        OrderLine.builder().productId(1L).quantity(1).unitPrice(BigDecimal.TEN).build(),
                        OrderLine.builder().productId(2L).quantity(1).unitPrice(BigDecimal.TEN).build(),
                        OrderLine.builder().productId(3L).quantity(1).unitPrice(BigDecimal.TEN).build(),
                        OrderLine.builder().productId(4L).quantity(1).unitPrice(BigDecimal.TEN).build(),
                        OrderLine.builder().productId(5L).quantity(1).unitPrice(BigDecimal.TEN).build()
                )))
                .createdAt(LocalDateTime.now())
                .build();

        OrderLine newLine = OrderLine.builder()
                .productId(6L)
                .quantity(1)
                .unitPrice(BigDecimal.TEN)
                .build();

        // When & Then
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> order.addOrIncrementLine(newLine)
        );

        assertEquals("Cannot add more than 5 different products to an order", exception.getMessage());
    }

    @Test
    void addOrIncrementLine_ShouldThrowException_WhenProductQuantityExceeds2() {
        // Given
        OrderLine existingLine = OrderLine.builder()
                .productId(1L)
                .quantity(2)
                .unitPrice(new BigDecimal("100.00"))
                .build();

        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(new ArrayList<>(List.of(existingLine)))
                .createdAt(LocalDateTime.now())
                .build();

        OrderLine newLine = OrderLine.builder()
                .productId(1L)
                .quantity(1)
                .unitPrice(new BigDecimal("100.00"))
                .build();

        // When & Then
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> order.addOrIncrementLine(newLine)
        );

        assertEquals("Cannot have more than 2 of the same product in an order", exception.getMessage());
    }

    @Test
    void pay_ShouldTransitionFromCartToPaid() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();

        // When
        order.pay();

        // Then
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertNotNull(order.getPayedAt());
    }

    @Test
    void pay_ShouldThrowException_WhenOrderIsNotCart() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.PAID)
                .lines(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();

        // When & Then
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> order.pay()
        );

        assertEquals("Can only pay orders in CART status", exception.getMessage());
    }

    @Test
    void cancel_ShouldTransitionFromCartToCanceled() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();

        // When
        order.cancel();

        // Then
        assertEquals(OrderStatus.CANCELED, order.getStatus());
        assertNotNull(order.getCanceledAt());
    }

    @Test
    void cancel_ShouldThrowException_WhenOrderIsNotCart() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.PAID)
                .lines(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();

        // When & Then
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> order.cancel()
        );

        assertEquals("Can only cancel orders in CART status", exception.getMessage());
    }

    @Test
    void ship_ShouldTransitionFromPaidToShipped() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.PAID)
                .lines(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .payedAt(LocalDateTime.now())
                .build();

        // When
        order.ship();

        // Then
        assertEquals(OrderStatus.SHIPPED, order.getStatus());
    }

    @Test
    void ship_ShouldThrowException_WhenOrderIsNotPaid() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();

        // When & Then
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> order.ship()
        );

        assertEquals("Can only ship orders in PAID status", exception.getMessage());
    }

    @Test
    void getTotalPrice_ShouldCalculateCorrectTotal() {
        // Given
        OrderLine line1 = OrderLine.builder()
                .productId(1L)
                .quantity(2)
                .unitPrice(new BigDecimal("100.00"))
                .build();

        OrderLine line2 = OrderLine.builder()
                .productId(2L)
                .quantity(1)
                .unitPrice(new BigDecimal("50.00"))
                .build();

        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(List.of(line1, line2))
                .createdAt(LocalDateTime.now())
                .build();

        // When
        BigDecimal totalPrice = order.getTotalPrice();

        // Then
        assertEquals(new BigDecimal("250.00"), totalPrice);
    }

    @Test
    void getTotalPrice_ShouldReturnZero_WhenNoLines() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();

        // When
        BigDecimal totalPrice = order.getTotalPrice();

        // Then
        assertEquals(BigDecimal.ZERO, totalPrice);
    }
}

