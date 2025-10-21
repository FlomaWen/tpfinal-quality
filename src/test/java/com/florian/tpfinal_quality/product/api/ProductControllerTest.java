package com.florian.tpfinal_quality.product.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.florian.tpfinal_quality.product.api.dto.ProductPatchRequest;
import com.florian.tpfinal_quality.product.api.dto.ProductRequest;
import com.florian.tpfinal_quality.product.domain.Product;
import com.florian.tpfinal_quality.product.domain.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    @Test
    void create_ShouldReturnCreatedProduct() throws Exception {
        // Given
        ProductRequest request = new ProductRequest(
                "Laptop",
                "High performance laptop",
                new BigDecimal("1500.00"),
                new BigDecimal("1200.00"),
                10,
                1L
        );

        Product product = Product.builder()
                .id(1L)
                .title("Laptop")
                .description("High performance laptop")
                .price(new BigDecimal("1500.00"))
                .promoPrice(new BigDecimal("1200.00"))
                .stock(10)
                .categoryId(1L)
                .build();

        when(productService.createProduct(any(ProductRequest.class))).thenReturn(product);

        // When & Then
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Laptop"))
                .andExpect(jsonPath("$.price").value(1500.00))
                .andExpect(jsonPath("$.stock").value(10));

        verify(productService, times(1)).createProduct(any(ProductRequest.class));
    }

    @Test
    void create_ShouldReturnBadRequest_WhenTitleIsTooShort() throws Exception {
        // Given
        ProductRequest request = new ProductRequest(
                "L",
                "Description",
                new BigDecimal("1500.00"),
                null,
                10,
                1L
        );

        // When & Then
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(productService, never()).createProduct(any(ProductRequest.class));
    }

    @Test
    void create_ShouldReturnBadRequest_WhenPriceIsNegative() throws Exception {
        // Given
        ProductRequest request = new ProductRequest(
                "Laptop",
                "Description",
                new BigDecimal("-10.00"),
                null,
                10,
                1L
        );

        // When & Then
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(productService, never()).createProduct(any(ProductRequest.class));
    }

    @Test
    void getById_ShouldReturnProduct() throws Exception {
        // Given
        Product product = Product.builder()
                .id(1L)
                .title("Laptop")
                .description("High performance laptop")
                .price(new BigDecimal("1500.00"))
                .stock(10)
                .categoryId(1L)
                .build();

        when(productService.getProduct(1L)).thenReturn(product);

        // When & Then
        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Laptop"));

        verify(productService, times(1)).getProduct(1L);
    }

    @Test
    void getAll_ShouldReturnAllProducts() throws Exception {
        // Given
        List<Product> products = Arrays.asList(
                Product.builder().id(1L).title("Laptop").description("Desc1").price(new BigDecimal("1500")).stock(10).categoryId(1L).build(),
                Product.builder().id(2L).title("Mouse").description("Desc2").price(new BigDecimal("25")).stock(50).categoryId(1L).build()
        );

        when(productService.getAllProducts()).thenReturn(products);

        // When & Then
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Laptop"))
                .andExpect(jsonPath("$[1].title").value("Mouse"));

        verify(productService, times(1)).getAllProducts();
    }

    @Test
    void patch_ShouldUpdateProduct() throws Exception {
        // Given
        ProductPatchRequest request = new ProductPatchRequest();
        request.setStock(20);

        Product updatedProduct = Product.builder()
                .id(1L)
                .title("Laptop")
                .description("High performance laptop")
                .price(new BigDecimal("1500.00"))
                .stock(20)
                .categoryId(1L)
                .build();

        when(productService.patchProduct(eq(1L), any(ProductPatchRequest.class))).thenReturn(updatedProduct);

        // When & Then
        mockMvc.perform(patch("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(20));

        verify(productService, times(1)).patchProduct(eq(1L), any(ProductPatchRequest.class));
    }

    @Test
    void delete_ShouldDeleteProduct() throws Exception {
        // Given
        doNothing().when(productService).deleteProduct(1L);

        // When & Then
        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNoContent());

        verify(productService, times(1)).deleteProduct(1L);
    }
}

