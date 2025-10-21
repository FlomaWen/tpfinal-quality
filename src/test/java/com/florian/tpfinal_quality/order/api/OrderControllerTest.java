package com.florian.tpfinal_quality.order.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.florian.tpfinal_quality.order.api.dto.AddProductToOrderRequest;
import com.florian.tpfinal_quality.order.api.dto.CreateOrderRequest;
import com.florian.tpfinal_quality.order.domain.Order;
import com.florian.tpfinal_quality.order.domain.OrderLine;
import com.florian.tpfinal_quality.order.domain.OrderService;
import com.florian.tpfinal_quality.order.domain.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @Test
    void create_ShouldReturnCreatedOrder() throws Exception {
        // Given
        CreateOrderRequest request = new CreateOrderRequest(1L, 2);

        OrderLine line = OrderLine.builder()
                .productId(1L)
                .quantity(2)
                .unitPrice(new BigDecimal("100.00"))
                .build();

        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(List.of(line))
                .totalPrice(new BigDecimal("200.00"))
                .createdAt(LocalDateTime.now())
                .build();

        when(orderService.createOrder(any(CreateOrderRequest.class))).thenReturn(order);

        // When & Then
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("CART"))
                .andExpect(jsonPath("$.totalPrice").value(200.00));

        verify(orderService, times(1)).createOrder(any(CreateOrderRequest.class));
    }

    @Test
    void create_ShouldReturnBadRequest_WhenQuantityIsZero() throws Exception {
        // Given
        CreateOrderRequest request = new CreateOrderRequest(1L, 0);

        // When & Then
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(orderService, never()).createOrder(any(CreateOrderRequest.class));
    }

    @Test
    void addProduct_ShouldAddProductToOrder() throws Exception {
        // Given
        AddProductToOrderRequest request = new AddProductToOrderRequest(2L, 1);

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
                .lines(Arrays.asList(line1, line2))
                .totalPrice(new BigDecimal("250.00"))
                .createdAt(LocalDateTime.now())
                .build();

        when(orderService.addProductToOrder(eq(1L), any(AddProductToOrderRequest.class))).thenReturn(order);

        // When & Then
        mockMvc.perform(post("/api/orders/1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines.length()").value(2))
                .andExpect(jsonPath("$.totalPrice").value(250.00));

        verify(orderService, times(1)).addProductToOrder(eq(1L), any(AddProductToOrderRequest.class));
    }

    @Test
    void getById_ShouldReturnOrder() throws Exception {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CART)
                .lines(List.of())
                .totalPrice(new BigDecimal("0.00"))
                .createdAt(LocalDateTime.now())
                .build();

        when(orderService.getOrder(1L)).thenReturn(order);

        // When & Then
        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("CART"));

        verify(orderService, times(1)).getOrder(1L);
    }

    @Test
    void getAll_ShouldReturnAllOrders() throws Exception {
        // Given
        List<Order> orders = Arrays.asList(
                Order.builder().id(1L).status(OrderStatus.CART).lines(List.of()).totalPrice(new BigDecimal("100")).createdAt(LocalDateTime.now()).build(),
                Order.builder().id(2L).status(OrderStatus.PAID).lines(List.of()).totalPrice(new BigDecimal("200")).createdAt(LocalDateTime.now()).build()
        );

        when(orderService.getAllOrders()).thenReturn(orders);

        // When & Then
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].status").value("CART"))
                .andExpect(jsonPath("$[1].status").value("PAID"));

        verify(orderService, times(1)).getAllOrders();
    }

    @Test
    void pay_ShouldPayOrder() throws Exception {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.PAID)
                .lines(List.of())
                .totalPrice(new BigDecimal("100.00"))
                .createdAt(LocalDateTime.now())
                .payedAt(LocalDateTime.now())
                .build();

        when(orderService.payOrder(1L)).thenReturn(order);

        // When & Then
        mockMvc.perform(post("/api/orders/1/pay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.payedAt").exists());

        verify(orderService, times(1)).payOrder(1L);
    }

    @Test
    void cancel_ShouldCancelOrder() throws Exception {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CANCELED)
                .lines(List.of())
                .totalPrice(new BigDecimal("100.00"))
                .createdAt(LocalDateTime.now())
                .canceledAt(LocalDateTime.now())
                .build();

        when(orderService.cancelOrder(1L)).thenReturn(order);

        // When & Then
        mockMvc.perform(post("/api/orders/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELED"))
                .andExpect(jsonPath("$.canceledAt").exists());

        verify(orderService, times(1)).cancelOrder(1L);
    }

    @Test
    void ship_ShouldShipOrder() throws Exception {
        // Given
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.SHIPPED)
                .lines(List.of())
                .totalPrice(new BigDecimal("100.00"))
                .createdAt(LocalDateTime.now())
                .payedAt(LocalDateTime.now())
                .build();

        when(orderService.shipOrder(1L)).thenReturn(order);

        // When & Then
        mockMvc.perform(post("/api/orders/1/ship"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHIPPED"));

        verify(orderService, times(1)).shipOrder(1L);
    }

    @Test
    void delete_ShouldDeleteOrder() throws Exception {
        // Given
        doNothing().when(orderService).deleteOrder(1L);

        // When & Then
        mockMvc.perform(delete("/api/orders/1"))
                .andExpect(status().isNoContent());

        verify(orderService, times(1)).deleteOrder(1L);
    }
}

