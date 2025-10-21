package com.florian.tpfinal_quality.product.api.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequest {
    @NotBlank
    @Size(min=3, max=100)
    private String title;

    @NotBlank
    @Size(min=3, max=500)
    private String description;

    @NotNull
    private BigDecimal price;

    private BigDecimal promoPrice;
    @Min(0)
    private int stock;
    private Long categoryId;
}