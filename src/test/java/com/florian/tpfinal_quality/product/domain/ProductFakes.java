package com.florian.tpfinal_quality.product.domain;

import java.math.BigDecimal;

public class ProductFakes {
    public static Product createProduct(Long id, String name, String description, BigDecimal price, Long categoryId, int stock) {
        return Product.builder()
                .id(id)
                .title(name)
                .description(description)
                .price(price)
                .stock(stock)
                .categoryId(categoryId)
                .build();
    }
}