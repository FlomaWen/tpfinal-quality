package com.florian.tpfinal_quality.order.domain;

import com.florian.tpfinal_quality.order.api.dto.AddProductToOrderRequest;
import com.florian.tpfinal_quality.order.api.dto.CreateOrderRequest;
import com.florian.tpfinal_quality.product.domain.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        List<OrderLine> lines = new ArrayList<>();

        for (var lineRequest : request.getLines()) {
            // Vérifier que le produit existe et a du stock
            var product = productRepository.findById(lineRequest.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + lineRequest.getProductId()));

            if (product.getStock() < lineRequest.getQuantity()) {
                throw new IllegalArgumentException("Not enough stock for product: " + lineRequest.getProductId());
            }

            // Créer la ligne de commande
            var line = OrderLine.builder()
                    .productId(product.getId())
                    .unitPrice(product.getPrice())
                    .quantity(lineRequest.getQuantity())
                    .build();

            lines.add(line);
        }

        // Créer la commande
        var order = Order.builder()
                .lines(lines)
                .build();

        return orderRepository.save(order);
    }

    @Transactional
    public Order addProductToOrder(Long orderId, AddProductToOrderRequest request) {
        var order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        // Vérifier que le produit existe et a du stock
        var product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + request.getProductId()));

        if (product.getStock() < request.getQuantity()) {
            throw new IllegalArgumentException("Not enough stock for product: " + request.getProductId());
        }

        // Créer la nouvelle ligne
        var newLine = OrderLine.builder()
                .productId(product.getId())
                .unitPrice(product.getPrice())
                .quantity(request.getQuantity())
                .build();

        // Ajouter ou incrémenter
        order.addOrIncrementLine(newLine);

        return orderRepository.save(order);
    }

    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public Order payOrder(Long orderId) {
        var order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        // Décrémenter le stock de chaque produit
        for (var line : order.getLines()) {
            var product = productRepository.findById(line.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + line.getProductId()));

            if (product.getStock() < line.getQuantity()) {
                throw new IllegalArgumentException("Not enough stock for product: " + line.getProductId());
            }

            product.decreaseStock(line.getQuantity());
            productRepository.save(product);
        }

        order.pay();
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelOrder(Long orderId) {
        var order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        order.cancel();
        return orderRepository.save(order);
    }

    @Transactional
    public Order shipOrder(Long orderId) {
        var order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        order.ship();
        return orderRepository.save(order);
    }

    @Transactional
    public void deleteOrder(Long id) {
        if (orderRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Order not found: " + id);
        }
        orderRepository.deleteById(id);
    }
}

