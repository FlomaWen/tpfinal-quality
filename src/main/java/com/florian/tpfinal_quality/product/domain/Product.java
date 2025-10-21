package com.florian.tpfinal_quality.product.domain;

import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;

@Getter
public class Product {
    private Long id;
    private final String title;
    private final String description;
    private final BigDecimal price;
    private final BigDecimal promoPrice; // nullable
    private int stock;
    private final Long categoryId;

    // Builder personnalisé qui applique les validations métier
    @Builder
    public Product(Long id, String title, String description, BigDecimal price, BigDecimal promoPrice, Integer stock, Long categoryId) {
        validateTitle(title);
        validateDescription(description);
        validatePrice(price);
        validatePromo(price, promoPrice);
        validateStock(stock != null ? stock : 0);

        this.id = id;
        this.title = title.trim();
        this.description = description.trim();
        this.price = price;
        this.promoPrice = promoPrice;
        this.stock = stock != null ? stock : 0;
        this.categoryId = categoryId;
    }

    public void decreaseStock(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("amount must be > 0");
        if (this.stock - amount < 0) throw new IllegalArgumentException("not enough stock");
        this.stock -= amount;
    }

    public void incrementStock(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("amount must be > 0");
        this.stock += amount;
    }

    // validations privées
    private void validateTitle(String t) {
        if (t == null || t.trim().length() < 3 || t.trim().length() > 100)
            throw new IllegalArgumentException("title length invalid");
    }
    private void validateDescription(String d) {
        if (d == null || d.trim().length() < 3 || d.trim().length() > 500)
            throw new IllegalArgumentException("description length invalid");
    }
    private void validatePrice(BigDecimal p) {
        if (p == null || p.compareTo(BigDecimal.ZERO) <= 0 || p.compareTo(new BigDecimal("30000")) >= 0)
            throw new IllegalArgumentException("price invalid");
    }
    private void validatePromo(BigDecimal p, BigDecimal promo) {
        if (promo != null && promo.compareTo(p) >= 0)
            throw new IllegalArgumentException("promo must be < price");
    }
    private void validateStock(int s) {
        if (s < 0) throw new IllegalArgumentException("stock must be >= 0");
    }
}

