package com.florian.tpfinal_quality.product.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductPatchRequest {
    @Size(min=3, max=100)
    private String title;

    @Size(min=3, max=500)
    private String description;

    private BigDecimal price;

    private BigDecimal promoPrice;

    @Min(0)
    private Integer stock;

    private Long categoryId;
}

