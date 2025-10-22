package com.florian.tpfinal_quality.category.api;

import com.florian.tpfinal_quality.category.domain.Category;
import com.florian.tpfinal_quality.category.api.dto.CategoryPatchRequest;
import com.florian.tpfinal_quality.category.api.dto.CategoryRequest;
import com.florian.tpfinal_quality.category.domain.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Category> create(@Valid @RequestBody CategoryRequest request) {
        log.info("CREATION CATEGORY: {}", request);
        final var category = categoryService.createCategory(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(category.getId())
                .toUri();

        return ResponseEntity.created(location).body(category);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> getById(@PathVariable Long id) {
        log.info("GET CATEGORY BY ID: {}", id);
        final var category = categoryService.getCategory(id);
        return ResponseEntity.ok().body(category);
    }

    @GetMapping
    public ResponseEntity<List<Category>> getAll() {
        log.info("GET ALL CATEGORIES");
        final var listCategories = categoryService.getAllCategories();
        return ResponseEntity.ok().body(listCategories);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Category> patch(@PathVariable Long id,
                                   @Valid @RequestBody CategoryPatchRequest request) {
        log.info("PATCH CATEGORY ID: {}, DATA: {}", id, request);
        final var category = categoryService.getCategory(id);
        return ResponseEntity.ok().body(category);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        log.info("DELETE CATEGORY ID: {}", id);
        categoryService.deleteCategory(id);
    }
}

