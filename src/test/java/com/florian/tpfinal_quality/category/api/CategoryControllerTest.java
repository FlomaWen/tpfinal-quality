package com.florian.tpfinal_quality.category.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.florian.tpfinal_quality.category.api.dto.CategoryPatchRequest;
import com.florian.tpfinal_quality.category.api.dto.CategoryRequest;
import com.florian.tpfinal_quality.category.domain.Category;
import com.florian.tpfinal_quality.category.domain.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CategoryService categoryService;

    @Test
    void create_ShouldReturnCreatedCategory() throws Exception {
        // Given
        CategoryRequest request = new CategoryRequest(
                "Electronics",
                "Electronic devices and accessories",
                "#FF5733"
        );

        Category category = Category.builder()
                .id(1L)
                .title("Electronics")
                .description("Electronic devices and accessories")
                .color("#FF5733")
                .build();

        when(categoryService.createCategory(any(CategoryRequest.class))).thenReturn(category);

        // When & Then
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Electronics"))
                .andExpect(jsonPath("$.color").value("#FF5733"));

        verify(categoryService, times(1)).createCategory(any(CategoryRequest.class));
    }

    @Test
    void create_ShouldReturnBadRequest_WhenTitleIsTooShort() throws Exception {
        // Given
        CategoryRequest request = new CategoryRequest(
                "E",
                "Description",
                "#FF5733"
        );

        // When & Then
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(categoryService, never()).createCategory(any(CategoryRequest.class));
    }

    @Test
    void create_ShouldReturnBadRequest_WhenDescriptionIsTooLong() throws Exception {
        // Given
        String longDescription = "a".repeat(501);
        CategoryRequest request = new CategoryRequest(
                "Electronics",
                longDescription,
                "#FF5733"
        );

        // When & Then
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(categoryService, never()).createCategory(any(CategoryRequest.class));
    }

    @Test
    void getById_ShouldReturnCategory() throws Exception {
        // Given
        Category category = Category.builder()
                .id(1L)
                .title("Electronics")
                .description("Electronic devices")
                .color("#FF5733")
                .build();

        when(categoryService.getCategory(1L)).thenReturn(category);

        // When & Then
        mockMvc.perform(get("/api/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Electronics"));

        verify(categoryService, times(1)).getCategory(1L);
    }

    @Test
    void getAll_ShouldReturnAllCategories() throws Exception {
        // Given
        List<Category> categories = Arrays.asList(
                Category.builder().id(1L).title("Electronics").description("Desc1").color("#FF5733").build(),
                Category.builder().id(2L).title("Books").description("Desc2").color("#33FF57").build()
        );

        when(categoryService.getAllCategories()).thenReturn(categories);

        // When & Then
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Electronics"))
                .andExpect(jsonPath("$[1].title").value("Books"));

        verify(categoryService, times(1)).getAllCategories();
    }

    @Test
    void patch_ShouldUpdateCategory() throws Exception {
        // Given
        CategoryPatchRequest request = new CategoryPatchRequest();
        request.setColor("#00FF00");

        Category updatedCategory = Category.builder()
                .id(1L)
                .title("Electronics")
                .description("Electronic devices")
                .color("#00FF00")
                .build();

        when(categoryService.patchCategory(eq(1L), any(CategoryPatchRequest.class))).thenReturn(updatedCategory);

        // When & Then
        mockMvc.perform(patch("/api/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.color").value("#00FF00"));

        verify(categoryService, times(1)).patchCategory(eq(1L), any(CategoryPatchRequest.class));
    }

    @Test
    void delete_ShouldDeleteCategory() throws Exception {
        // Given
        doNothing().when(categoryService).deleteCategory(1L);

        // When & Then
        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isNoContent());

        verify(categoryService, times(1)).deleteCategory(1L);
    }
}

