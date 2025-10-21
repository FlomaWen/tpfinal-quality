package com.florian.tpfinal_quality.order.api;

import com.florian.tpfinal_quality.order.domain.Order;
import com.florian.tpfinal_quality.order.api.dto.AddProductToOrderRequest;
import com.florian.tpfinal_quality.order.api.dto.CreateOrderRequest;
import com.florian.tpfinal_quality.order.domain.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order create(@Valid @RequestBody CreateOrderRequest request) {
        log.info("CREATION ORDER: {}", request);
        return orderService.createOrder(request);
    }

    @PostMapping("/{id}/products")
    public Order addProduct(@PathVariable Long id,
                           @Valid @RequestBody AddProductToOrderRequest request) {
        log.info("ADD PRODUCT TO ORDER {}: {}", id, request);
        return orderService.addProductToOrder(id, request);
    }

    @GetMapping("/{id}")
    public Order getById(@PathVariable Long id) {
        log.info("GET ORDER BY ID: {}", id);
        return orderService.getOrder(id);
    }

    @GetMapping
    public List<Order> getAll() {
        log.info("GET ALL ORDERS");
        return orderService.getAllOrders();
    }

    @PostMapping("/{id}/pay")
    public Order pay(@PathVariable Long id) {
        log.info("PAY ORDER: {}", id);
        return orderService.payOrder(id);
    }

    @PostMapping("/{id}/cancel")
    public Order cancel(@PathVariable Long id) {
        log.info("CANCEL ORDER: {}", id);
        return orderService.cancelOrder(id);
    }

    @PostMapping("/{id}/ship")
    public Order ship(@PathVariable Long id) {
        log.info("SHIP ORDER: {}", id);
        return orderService.shipOrder(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        log.info("DELETE ORDER: {}", id);
        orderService.deleteOrder(id);
    }
}

