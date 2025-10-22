package com.florian.tpfinal_quality.category.api;

import com.florian.tpfinal_quality.common.AbstractRestControllerTest;
import com.florian.tpfinal_quality.category.api.dto.CategoryRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CategoryControllerE2ETest extends AbstractRestControllerTest {
    @Override
    protected String getEndpoint() {
        return "/api/categories";
    }

    @Test
    void createAndGetCategory_shouldReturnCategory() throws Exception {
        CategoryRequest request = new CategoryRequest(
                "Catégorie E2E",
                "Description E2E assez longue pour être valide",
                "#123456"
        );
        String json = objectMapper.writeValueAsString(request);

        // Création
        String location = mockMvc.perform(post(getEndpoint())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        org.junit.jupiter.api.Assertions.assertNotNull(location);
        // Récupération
        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Catégorie E2E"));
    }
}
