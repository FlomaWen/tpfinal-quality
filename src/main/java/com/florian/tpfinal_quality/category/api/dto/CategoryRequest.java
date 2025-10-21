package com.florian.tpfinal_quality.category.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryRequest {
    @NotBlank
    @Size(min=3, max=100)
    private String title;

    @NotBlank
    @Size(min=3, max=500)
    private String description;

    private String color;
}

