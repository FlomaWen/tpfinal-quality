package com.florian.tpfinal_quality.order.api;

import com.florian.tpfinal_quality.order.domain.Order;
import com.florian.tpfinal_quality.order.api.dto.AddProductToOrderRequest;
import com.florian.tpfinal_quality.order.api.dto.CreateOrderRequest;
import com.florian.tpfinal_quality.order.domain.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Order> create(@Valid @RequestBody CreateOrderRequest request) {
        log.info("CREATION ORDER: {}", request);

        final var order = orderService.createOrder(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(order.getId())
                .toUri();
        return ResponseEntity.created(location).body(order);
    }

    @PostMapping("/{id}/products")
    public ResponseEntity<Order> addProduct(@PathVariable Long id,
                           @Valid @RequestBody AddProductToOrderRequest request) {
        log.info("ADD PRODUCT TO ORDER {}: {}", id, request);
        final var order = orderService.addProductToOrder(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getById(@PathVariable Long id) {
        log.info("GET ORDER BY ID: {}", id);
        final var order = orderService.getOrder(id);
        return ResponseEntity.ok(order);
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAll() {
        log.info("GET ALL ORDERS");
        final var order = orderService.getAllOrders();
        return ResponseEntity.ok(order);
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<Order> pay(@PathVariable Long id) {
        log.info("PAY ORDER: {}", id);
        final var order = orderService.payOrder(id);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Order> cancel(@PathVariable Long id) {
        log.info("CANCEL ORDER: {}", id);
        final var order = orderService.cancelOrder(id);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/{id}/ship")
    public ResponseEntity<Order> ship(@PathVariable Long id) {
        log.info("SHIP ORDER: {}", id);
        final var order = orderService.shipOrder(id);
        return ResponseEntity.ok(order);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        log.info("DELETE ORDER: {}", id);
        orderService.deleteOrder(id);
    }
}

