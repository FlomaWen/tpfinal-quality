package com.florian.tpfinal_quality.category.domain;

import lombok.Builder;
import lombok.Getter;

@Getter
public class Category {
    private Long id;
    private final String title;
    private final String description;
    private final String color;

    @Builder
    public Category(Long id, String title, String description, String color) {
        validateTitle(title);
        validateDescription(description);

        this.id = id;
        this.title = title.trim();
        this.description = description.trim();
        this.color = color != null ? color.trim() : null;
    }

    private void validateTitle(String t) {
        if (t == null || t.trim().length() < 3 || t.trim().length() > 100)
            throw new IllegalArgumentException("title length invalid");
    }

    private void validateDescription(String d) {
        if (d == null || d.trim().length() < 3 || d.trim().length() > 500)
            throw new IllegalArgumentException("description length invalid");
    }
}

