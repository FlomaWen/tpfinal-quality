package com.florian.tpfinal_quality.product.api;

import com.florian.tpfinal_quality.common.AbstractRestControllerTest;
import com.florian.tpfinal_quality.product.api.dto.ProductRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProductControllerE2ETest extends AbstractRestControllerTest {
    @Override
    protected String getEndpoint() {
        return "/api/products";
    }

    @Test
    void createAndGetProduct_shouldReturnProduct() throws Exception {
        ProductRequest request = new ProductRequest(
                "Produit E2E",
                "Description E2E",
                java.math.BigDecimal.valueOf(99.99),
                java.math.BigDecimal.valueOf(89.99),
                10,
                1L
        );
        String json = objectMapper.writeValueAsString(request);

        String location = mockMvc.perform(post(getEndpoint())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        org.junit.jupiter.api.Assertions.assertNotNull(location);
        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Produit E2E"));
    }
}
