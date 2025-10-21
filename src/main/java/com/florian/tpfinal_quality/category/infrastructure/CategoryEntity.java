package com.florian.tpfinal_quality.category.infrastructure;

import com.florian.tpfinal_quality.category.domain.Category;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(length = 50)
    private String color;

    // Conversion Entity -> Domain
    public Category toDomain() {
        return Category.builder()
                .id(this.id)
                .title(this.title)
                .description(this.description)
                .color(this.color)
                .build();
    }

    // Conversion Domain -> Entity
    public static CategoryEntity fromDomain(Category category) {
        return CategoryEntity.builder()
                .id(category.getId())
                .title(category.getTitle())
                .description(category.getDescription())
                .color(category.getColor())
                .build();
    }
}

