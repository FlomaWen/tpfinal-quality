package com.florian.tpfinal_quality.category.domain;

import com.florian.tpfinal_quality.category.api.dto.CategoryPatchRequest;
import com.florian.tpfinal_quality.category.api.dto.CategoryRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static com.florian.tpfinal_quality.category.domain.CategoryFakes.createCategory;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void createCategory_ShouldSaveAndReturnCategory() {
        // Given
        CategoryRequest request = new CategoryRequest(
                "Electronics",
                "Description valide pour test",
                "#FF5733"
        );
        Category savedCategory = Category.builder()
                .id(1L)
                .title(request.getTitle())
                .description(request.getDescription())
                .color(request.getColor())
                .build();
        when(categoryRepository.save(any(Category.class))).thenReturn(savedCategory);

        // When
        Category result = categoryService.createCategory(request);

        // Then
        assertNotNull(result);
        assertEquals("Electronics", result.getTitle());
        assertEquals("#FF5733", result.getColor());
        verify(categoryRepository, times(1)).save(any(Category.class));
    }

    @Test
    void getCategory_ShouldReturnCategory_WhenCategoryExists() {
        // Given
        Category category = createCategory(1L, "Electronics");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        // When
        Category result = categoryService.getCategory(1L);
        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Electronics", result.getTitle());
        verify(categoryRepository, times(1)).findById(1L);
    }

    @Test
    void getCategory_ShouldThrowException_WhenCategoryNotFound() {
        // Given
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.getCategory(999L)
        );

        assertEquals("Category not found with id: 999", exception.getMessage());
        verify(categoryRepository, times(1)).findById(999L);
    }

    @Test
    void getAllCategories_ShouldReturnAllCategories() {
        // Given
        List<Category> categories = List.of(
                createCategory(1L, "Electronics"),
                createCategory(2L, "Books")
        );
        when(categoryRepository.findAll()).thenReturn(categories);
        // When
        List<Category> result = categoryService.getAllCategories();
        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Electronics", result.get(0).getTitle());
        assertEquals("Books", result.get(1).getTitle());
        verify(categoryRepository, times(1)).findAll();
    }

    @Test
    void patchCategory_ShouldUpdateOnlyProvidedFields() {
        // Given
        Category existingCategory = createCategory(1L, "Electronics");
        CategoryPatchRequest request = new CategoryPatchRequest();
        request.setColor("#00FF00");
        Category updatedCategory = Category.builder()
                .id(1L)
                .title(existingCategory.getTitle())
                .description(existingCategory.getDescription())
                .color(request.getColor())
                .build();
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existingCategory));
        when(categoryRepository.save(any(Category.class))).thenReturn(updatedCategory);
        // When
        Category result = categoryService.patchCategory(1L, request);
        // Then
        assertNotNull(result);
        assertEquals("#00FF00", result.getColor());
        assertEquals("Electronics", result.getTitle());
        verify(categoryRepository, times(1)).findById(1L);
        verify(categoryRepository, times(1)).save(any(Category.class));
    }

    @Test
    void patchCategory_ShouldThrowException_WhenCategoryNotFound() {
        // Given
        CategoryPatchRequest request = new CategoryPatchRequest();
        request.setColor("#00FF00");

        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.patchCategory(999L, request)
        );

        assertEquals("Category not found with id: 999", exception.getMessage());
        verify(categoryRepository, times(1)).findById(999L);
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void deleteCategory_ShouldDeleteCategory_WhenCategoryExists() {
        // Given
        Category category = createCategory(1L, "Electronics");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        doNothing().when(categoryRepository).deleteById(1L);
        // When
        categoryService.deleteCategory(1L);
        // Then
        verify(categoryRepository, times(1)).findById(1L);
        verify(categoryRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteCategory_ShouldThrowException_WhenCategoryNotFound() {
        // Given
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.deleteCategory(999L)
        );

        assertEquals("Category not found with id: 999", exception.getMessage());
        verify(categoryRepository, times(1)).findById(999L);
        verify(categoryRepository, never()).deleteById(any());
    }
}
