package com.florian.tpfinal_quality.category.domain;

import com.florian.tpfinal_quality.category.api.dto.CategoryPatchRequest;
import com.florian.tpfinal_quality.category.api.dto.CategoryRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public Category createCategory(CategoryRequest request) {
        final var newCategory = Category.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .color(request.getColor())
                .build();

        return categoryRepository.save(newCategory);
    }

    public Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + id));
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Transactional
    public Category patchCategory(Long id, CategoryPatchRequest request) {
        final var existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + id));

        final var updatedCategory = Category.builder()
                .id(existingCategory.getId())
                .title(request.getTitle() != null ? request.getTitle() : existingCategory.getTitle())
                .description(request.getDescription() != null ? request.getDescription() : existingCategory.getDescription())
                .color(request.getColor() != null ? request.getColor() : existingCategory.getColor())
                .build();

        return categoryRepository.save(updatedCategory);
    }

    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.findById(id).isPresent()) {
            throw new IllegalArgumentException("Category not found with id: " + id);
        }
        categoryRepository.deleteById(id);
    }
}

