package com.florian.tpfinal_quality.category.domain;

public class CategoryFakes {
    public static Category createCategory(Long id, String name) {
        return Category.builder()
                .id(id)
                .title(name)
                .description("Description valide pour test")
                .color("#FF5733")
                .build();
    }
}
