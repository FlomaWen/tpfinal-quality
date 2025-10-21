package com.florian.tpfinal_quality.category.api;

import com.florian.tpfinal_quality.category.domain.Category;
import com.florian.tpfinal_quality.category.api.dto.CategoryPatchRequest;
import com.florian.tpfinal_quality.category.api.dto.CategoryRequest;
import com.florian.tpfinal_quality.category.domain.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Category create(@Valid @RequestBody CategoryRequest request) {
        log.info("CREATION CATEGORY: {}", request);
        return categoryService.createCategory(request);
    }

    @GetMapping("/{id}")
    public Category getById(@PathVariable Long id) {
        log.info("GET CATEGORY BY ID: {}", id);
        return categoryService.getCategory(id);
    }

    @GetMapping
    public List<Category> getAll() {
        log.info("GET ALL CATEGORIES");
        return categoryService.getAllCategories();
    }

    @PatchMapping("/{id}")
    public Category patch(@PathVariable Long id,
                         @Valid @RequestBody CategoryPatchRequest request) {
        log.info("PATCH CATEGORY ID: {}, DATA: {}", id, request);
        return categoryService.patchCategory(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        log.info("DELETE CATEGORY ID: {}", id);
        categoryService.deleteCategory(id);
    }
}

