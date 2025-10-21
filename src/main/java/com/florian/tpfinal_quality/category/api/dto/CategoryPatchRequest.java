package com.florian.tpfinal_quality.category.api.dto;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryPatchRequest {
    @Size(min=3, max=100)
    private String title;

    @Size(min=3, max=500)
    private String description;

    private String color;
}

