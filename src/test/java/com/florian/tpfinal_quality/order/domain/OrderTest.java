package com.florian.tpfinal_quality.order.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.florian.tpfinal_quality.order.domain.OrderFakes.createOrder;
import static com.florian.tpfinal_quality.order.domain.OrderFakes.createOrderLine;
import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void addOrIncrementLine_ShouldAddNewLine_WhenProductNotInOrder() {
        // Given
        OrderLine existingLine = createOrderLine(2L, 1, new BigDecimal("50.00"));

        Order order = createOrder(List.of(existingLine), OrderStatus.CART, LocalDateTime.now());

        OrderLine newLine = createOrderLine(1L, 1, new BigDecimal("100.00"));

        // When
        order.addOrIncrementLine(newLine);

        // Then
        assertEquals(2, order.getLines().size());
        List<Long> productIds = order.getLines().stream().map(OrderLine::getProductId).toList();
        assertTrue(productIds.contains(1L));
        assertTrue(productIds.contains(2L));
    }

    @Test
    void addOrIncrementLine_ShouldIncrementQuantity_WhenProductAlreadyInOrder() {
        // Given
        OrderLine existingLine = createOrderLine(1L, 1, new BigDecimal("100.00"));
        Order order = createOrder(new ArrayList<>(List.of(existingLine)), OrderStatus.CART, LocalDateTime.now());
        OrderLine newLine = createOrderLine(1L, 1, new BigDecimal("100.00"));
        // When
        order.addOrIncrementLine(newLine);
        // Then
        assertEquals(1, order.getLines().size());
        assertEquals(2, order.getLines().get(0).getQuantity());
    }

    @Test
    void addOrIncrementLine_ShouldThrowException_WhenOrderHas5Products() {
        // Given
        List<OrderLine> lines = List.of(
            createOrderLine(1L, 1, BigDecimal.TEN),
            createOrderLine(2L, 1, BigDecimal.TEN),
            createOrderLine(3L, 1, BigDecimal.TEN),
            createOrderLine(4L, 1, BigDecimal.TEN),
            createOrderLine(5L, 1, BigDecimal.TEN)
        );
        Order order = createOrder(new ArrayList<>(lines), OrderStatus.CART, LocalDateTime.now());
        OrderLine newLine = createOrderLine(6L, 1, BigDecimal.TEN);
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> order.addOrIncrementLine(newLine)
        );
        assertEquals("max 5 products allowed", exception.getMessage());
    }

    @Test
    void addOrIncrementLine_ShouldThrowException_WhenProductQuantityExceeds2() {
        // Given
        OrderLine existingLine = createOrderLine(1L, 2, new BigDecimal("100.00"));
        Order order = createOrder(new ArrayList<>(List.of(existingLine)), OrderStatus.CART, LocalDateTime.now());
        OrderLine newLine = createOrderLine(1L, 1, new BigDecimal("100.00"));
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> order.addOrIncrementLine(newLine)
        );
        assertEquals("max 2 of same product", exception.getMessage());
    }

    @Test
    void pay_ShouldTransitionFromCartToPaid() {
        // Given
        OrderLine line = createOrderLine(1L, 1, new BigDecimal("100.00"));
        Order order = createOrder(List.of(line), OrderStatus.CART, LocalDateTime.now());
        // When
        order.pay();
        // Then
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertNotNull(order.getPaidAt());
    }

    @Test
    void pay_ShouldThrowException_WhenOrderIsNotCart() {
        // Given
        OrderLine line = createOrderLine(1L, 1, new BigDecimal("100.00"));
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.PAID)
                .lines(List.of(line))
                .createdAt(LocalDateTime.now())
                .paidAt(LocalDateTime.now())
                .build();
        // When & Then
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> order.pay()
        );
        assertEquals("Only CART orders can be paid", exception.getMessage());
    }

    @Test
    void cancel_ShouldTransitionFromCartToCanceled() {
        // Given
        OrderLine line = createOrderLine(1L, 1, new BigDecimal("100.00"));
        Order order = createOrder(List.of(line), OrderStatus.CART, LocalDateTime.now());
        // When
        order.cancel();
        // Then
        assertEquals(OrderStatus.CANCELED, order.getStatus());
        assertNotNull(order.getCanceledAt());
    }

    @Test
    void cancel_ShouldThrowException_WhenOrderIsNotCart() {
        // Given
        OrderLine line = createOrderLine(1L, 1, new BigDecimal("100.00"));
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.PAID)
                .lines(List.of(line))
                .createdAt(LocalDateTime.now())
                .paidAt(LocalDateTime.now())
                .build();
        // When & Then
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> order.cancel()
        );
        assertEquals("Only CART orders can be canceled", exception.getMessage());
    }

    @Test
    void ship_ShouldTransitionFromPaidToShipped() {
        // Given
        OrderLine line = createOrderLine(1L, 1, new BigDecimal("100.00"));
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.PAID)
                .lines(List.of(line))
                .createdAt(LocalDateTime.now())
                .paidAt(LocalDateTime.now())
                .build();
        // When
        order.ship();
        // Then
        assertEquals(OrderStatus.SHIPPED, order.getStatus());
    }

    @Test
    void ship_ShouldThrowException_WhenOrderIsNotPaid() {
        // Given
        OrderLine line = createOrderLine(1L, 1, new BigDecimal("100.00"));
        Order order = createOrder(List.of(line), OrderStatus.CART, LocalDateTime.now());
        // When & Then
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> order.ship()
        );
        assertEquals("Only PAID orders can be shipped", exception.getMessage());
    }

    @Test
    void getTotalPrice_ShouldCalculateCorrectTotal() {
        // Given
        OrderLine line1 = createOrderLine(1L, 2, new BigDecimal("100.00"));
        OrderLine line2 = createOrderLine(2L, 1, new BigDecimal("50.00"));
        Order order = createOrder(List.of(line1, line2), OrderStatus.CART, LocalDateTime.now());
        // When
        BigDecimal totalPrice = order.getTotalPrice();
        // Then
        assertEquals(new BigDecimal("250.00"), totalPrice);
    }
}
