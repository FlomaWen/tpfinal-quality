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

import static com.florian.tpfinal_quality.order.domain.OrderFakes.createOrder;
import static com.florian.tpfinal_quality.order.domain.OrderFakes.createOrderLine;
import static com.florian.tpfinal_quality.order.domain.OrderFakes.createOrderLineRequest;
import static com.florian.tpfinal_quality.order.domain.OrderFakes.createOrderRequest;
import static com.florian.tpfinal_quality.product.domain.ProductFakes.createProduct;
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
        Product product = createProduct(1L, "Laptop", "High performance laptop", new BigDecimal("1500.00"), 1L, 5);
        OrderLineRequest lineRequest = createOrderLineRequest(1L, 2);
        CreateOrderRequest request = createOrderRequest(List.of(lineRequest));
        OrderLine line = createOrderLine(1L, 2, new BigDecimal("1500.00"));
        Order savedOrder = createOrder(List.of(line), OrderStatus.CART, LocalDateTime.now());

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
        OrderLineRequest lineRequest = createOrderLineRequest(999L, 2);
        CreateOrderRequest request = createOrderRequest(List.of(lineRequest));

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
        Product product = createProduct(1L, "Laptop", "High performance laptop", new BigDecimal("1500.00"), 1L, 1);
        OrderLineRequest lineRequest = createOrderLineRequest(1L, 5);
        CreateOrderRequest request = createOrderRequest(List.of(lineRequest));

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
        Product product = createProduct(2L, "Mouse", "Wireless mouse", new BigDecimal("25.00"), 1L, 50);
        OrderLine initialLine = createOrderLine(1L, 1, new BigDecimal("100.00"));
        Order existingOrder = createOrder(new ArrayList<>(List.of(initialLine)), OrderStatus.CART, LocalDateTime.now());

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
        OrderLine line = createOrderLine(1L, 1, new BigDecimal("100.00"));
        Order order = createOrder(List.of(line), OrderStatus.CART, LocalDateTime.now());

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
        OrderLine line1 = createOrderLine(1L, 1, new BigDecimal("100.00"));
        OrderLine line2 = createOrderLine(2L, 1, new BigDecimal("200.00"));
        List<Order> orders = Arrays.asList(
                createOrder(List.of(line1), OrderStatus.CART, LocalDateTime.now()),
                createOrder(List.of(line2), OrderStatus.PAID, LocalDateTime.now())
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
        Product product = createProduct(1L, "Laptop", "High performance laptop", new BigDecimal("1500.00"), 1L, 10);
        OrderLine line = createOrderLine(1L, 2, new BigDecimal("1500.00"));
        Order order = createOrder(new ArrayList<>(List.of(line)), OrderStatus.CART, LocalDateTime.now());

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
        Product product = createProduct(1L, "Laptop", "High performance laptop", new BigDecimal("1500.00"), 1L, 1);
        OrderLine line = createOrderLine(1L, 2, new BigDecimal("1500.00"));
        Order order = createOrder(List.of(line), OrderStatus.CART, LocalDateTime.now());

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
        OrderLine line = createOrderLine(1L, 1, new BigDecimal("100.00"));
        Order order = createOrder(List.of(line), OrderStatus.CART, LocalDateTime.now());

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
        OrderLine line = createOrderLine(1L, 1, new BigDecimal("100.00"));
        Order order = createOrder(List.of(line), OrderStatus.PAID, LocalDateTime.now());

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
        OrderLine line = createOrderLine(1L, 1, new BigDecimal("100.00"));
        Order order = createOrder(List.of(line), OrderStatus.CART, LocalDateTime.now());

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
