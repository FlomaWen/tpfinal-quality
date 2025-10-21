package com.florian.tpfinal_quality.order.infrastructure;

import com.florian.tpfinal_quality.order.domain.Order;
import com.florian.tpfinal_quality.order.domain.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderLineEntity> lines = new ArrayList<>();

    private LocalDateTime paidAt;
    private LocalDateTime canceledAt;
    private LocalDateTime shippedAt;

    // Conversion Entity -> Domain
    public Order toDomain() {
        return Order.builder()
                .id(this.id)
                .createdAt(this.createdAt)
                .status(this.status)
                .lines(this.lines.stream().map(OrderLineEntity::toDomain).collect(Collectors.toList()))
                .paidAt(this.paidAt)
                .canceledAt(this.canceledAt)
                .shippedAt(this.shippedAt)
                .build();
    }

    // Conversion Domain -> Entity
    public static OrderEntity fromDomain(Order order) {
        OrderEntity entity = OrderEntity.builder()
                .id(order.getId())
                .createdAt(order.getCreatedAt())
                .status(order.getStatus())
                .paidAt(order.getPaidAt())
                .canceledAt(order.getCanceledAt())
                .shippedAt(order.getShippedAt())
                .build();

        List<OrderLineEntity> lineEntities = order.getLines().stream()
                .map(line -> OrderLineEntity.fromDomain(line, entity))
                .collect(Collectors.toList());

        entity.setLines(lineEntities);

        return entity;
    }
}

