package com.florian.tpfinal_quality.order.domain;

import com.florian.tpfinal_quality.order.api.dto.AddProductToOrderRequest;
import com.florian.tpfinal_quality.order.api.dto.CreateOrderRequest;
import com.florian.tpfinal_quality.order.api.dto.OrderLineRequest;
import com.florian.tpfinal_quality.product.domain.Product;
import com.florian.tpfinal_quality.product.domain.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_ShouldCreateOrderWithLines() {
        // Given
        Product product = Product.builder()
                .id(1L)
                .title("Laptop")
                .price(new BigDecimal("1500.00"))
                .stock(10)
                .build();

        OrderLineRequest lineRequest = new OrderLineRequest(1L, 2);
        CreateOrderRequest request = new CreateOrderRequest(List.of(lineRequest));

        Order savedOrder = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        // When
        Order result = orderService.createOrder(request);

        // Then
        assertNotNull(result);
        assertEquals(OrderStatus.CART, result.getStatus());
        verify(productRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void createOrder_ShouldThrowException_WhenProductNotFound() {
        // Given
        OrderLineRequest lineRequest = new OrderLineRequest(999L, 2);
        CreateOrderRequest request = new CreateOrderRequest(List.of(lineRequest));

        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(request)
        );

        assertEquals("Product not found: 999", exception.getMessage());
        verify(productRepository, times(1)).findById(999L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createOrder_ShouldThrowException_WhenNotEnoughStock() {
        // Given
        Product product = Product.builder()
                .id(1L)
                .title("Laptop")
                .price(new BigDecimal("1500.00"))
                .stock(1)
                .build();

        OrderLineRequest lineRequest = new OrderLineRequest(1L, 5);
        CreateOrderRequest request = new CreateOrderRequest(List.of(lineRequest));

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(request)
        );

        assertEquals("Not enough stock for product: 1", exception.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void addProductToOrder_ShouldAddProductToExistingOrder() {
        // Given
        Product product = Product.builder()
                .id(2L)
                .title("Mouse")
                .price(new BigDecimal("25.00"))
                .stock(50)
                .build();

        Order existingOrder = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();

        AddProductToOrderRequest request = new AddProductToOrderRequest(2L, 1);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(existingOrder));
        when(productRepository.findById(2L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenReturn(existingOrder);

        // When
        Order result = orderService.addProductToOrder(1L, request);

        // Then
        assertNotNull(result);
        verify(orderRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).findById(2L);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void addProductToOrder_ShouldThrowException_WhenOrderNotFound() {
        // Given
        AddProductToOrderRequest request = new AddProductToOrderRequest(1L, 1);
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.addProductToOrder(999L, request)
        );

        assertEquals("Order not found: 999", exception.getMessage());
        verify(orderRepository, times(1)).findById(999L);
    }

    @Test
    void getOrder_ShouldReturnOrder_WhenOrderExists() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        // When
        Order result = orderService.getOrder(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    void getOrder_ShouldThrowException_WhenOrderNotFound() {
        // Given
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.getOrder(999L)
        );

        assertEquals("Order not found: 999", exception.getMessage());
    }

    @Test
    void getAllOrders_ShouldReturnAllOrders() {
        // Given
        List<Order> orders = Arrays.asList(
                Order.builder().id(1L).status(OrderStatus.CART).lines(new ArrayList<>()).createdAt(LocalDateTime.now()).build(),
                Order.builder().id(2L).status(OrderStatus.PAID).lines(new ArrayList<>()).createdAt(LocalDateTime.now()).build()
        );

        when(orderRepository.findAll()).thenReturn(orders);

        // When
        List<Order> result = orderService.getAllOrders();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(orderRepository, times(1)).findAll();
    }

    @Test
    void payOrder_ShouldPayOrderAndDecrementStock() {
        // Given
        Product product = Product.builder()
                .id(1L)
                .title("Laptop")
                .price(new BigDecimal("1500.00"))
                .stock(10)
                .build();

        OrderLine line = OrderLine.builder()
                .productId(1L)
                .quantity(2)
                .unitPrice(new BigDecimal("1500.00"))
                .build();

        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(new ArrayList<>(List.of(line)))
                .createdAt(LocalDateTime.now())
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        // When
        Order result = orderService.payOrder(1L);

        // Then
        assertNotNull(result);
        verify(orderRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void payOrder_ShouldThrowException_WhenNotEnoughStock() {
        // Given
        Product product = Product.builder()
                .id(1L)
                .title("Laptop")
                .price(new BigDecimal("1500.00"))
                .stock(1)
                .build();

        OrderLine line = OrderLine.builder()
                .productId(1L)
                .quantity(5)
                .unitPrice(new BigDecimal("1500.00"))
                .build();

        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(List.of(line))
                .createdAt(LocalDateTime.now())
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.payOrder(1L)
        );

        assertEquals("Not enough stock for product: 1", exception.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void cancelOrder_ShouldCancelOrder() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        // When
        Order result = orderService.cancelOrder(1L);

        // Then
        assertNotNull(result);
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void shipOrder_ShouldShipOrder() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.PAID)
                .lines(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .payedAt(LocalDateTime.now())
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        // When
        Order result = orderService.shipOrder(1L);

        // Then
        assertNotNull(result);
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void deleteOrder_ShouldDeleteOrder_WhenOrderExists() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(new ArrayList<>())
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        doNothing().when(orderRepository).deleteById(1L);

        // When
        orderService.deleteOrder(1L);

        // Then
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteOrder_ShouldThrowException_WhenOrderNotFound() {
        // Given
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.deleteOrder(999L)
        );

        assertEquals("Order not found: 999", exception.getMessage());
        verify(orderRepository, times(1)).findById(999L);
        verify(orderRepository, never()).deleteById(any());
    }
}

