package com.florian.tpfinal_quality.product.infrastructure;

import com.florian.tpfinal_quality.product.domain.Product;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "product")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(precision = 10, scale = 2)
    private BigDecimal promoPrice;

    @Column(nullable = false)
    private int stock;

    @Column(name = "category_id")
    private Long categoryId;

    public Product toDomain() {
        return Product.builder()
                .id(id)
                .title(title)
                .description(description)
                .price(price)
                .promoPrice(promoPrice)
                .stock(stock)
                .categoryId(categoryId)
                .build();
    }

    public static ProductEntity fromDomainToEntity (Product product) {
        return ProductEntity.builder()
                .id(product.getId())
                .title(product.getTitle())
                .description(product.getDescription())
                .price(product.getPrice())
                .promoPrice(product.getPromoPrice())
                .stock(product.getStock())
                .categoryId(product.getCategoryId())
                .build();
    }
}
