package com.florian.tpfinal_quality.order.infrastructure;

import com.florian.tpfinal_quality.order.domain.OrderLine;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_lines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderLineEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private Integer quantity;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private OrderEntity order;

    // Conversion Entity -> Domain
    public OrderLine toDomain() {
        return OrderLine.builder()
                .id(this.id)
                .productId(this.productId)
                .unitPrice(this.unitPrice)
                .quantity(this.quantity)
                .build();
    }

    // Conversion Domain -> Entity
    public static OrderLineEntity fromDomain(OrderLine line, OrderEntity orderEntity) {
        return OrderLineEntity.builder()
                .id(line.getId())
                .productId(line.getProductId())
                .unitPrice(line.getUnitPrice())
                .quantity(line.getQuantity())
                .order(orderEntity)
                .build();
    }
}

