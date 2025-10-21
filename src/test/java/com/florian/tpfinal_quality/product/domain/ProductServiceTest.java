package com.florian.tpfinal_quality.product.domain;

import com.florian.tpfinal_quality.product.api.dto.ProductPatchRequest;
import com.florian.tpfinal_quality.product.api.dto.ProductRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void createProduct_ShouldSaveAndReturnProduct() {
        // Given
        ProductRequest request = new ProductRequest(
                "Laptop",
                "High performance laptop",
                new BigDecimal("1500.00"),
                new BigDecimal("1200.00"),
                10,
                1L
        );

        Product savedProduct = Product.builder()
                .id(1L)
                .title("Laptop")
                .description("High performance laptop")
                .price(new BigDecimal("1500.00"))
                .promoPrice(new BigDecimal("1200.00"))
                .stock(10)
                .categoryId(1L)
                .build();

        when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

        // When
        Product result = productService.createProduct(request);

        // Then
        assertNotNull(result);
        assertEquals("Laptop", result.getTitle());
        assertEquals(new BigDecimal("1500.00"), result.getPrice());
        assertEquals(10, result.getStock());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void getProduct_ShouldReturnProduct_WhenProductExists() {
        // Given
        Product product = Product.builder()
                .id(1L)
                .title("Laptop")
                .description("High performance laptop")
                .price(new BigDecimal("1500.00"))
                .stock(10)
                .categoryId(1L)
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // When
        Product result = productService.getProduct(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Laptop", result.getTitle());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void getProduct_ShouldThrowException_WhenProductNotFound() {
        // Given
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> productService.getProduct(999L)
        );

        assertEquals("Product not found with id: 999", exception.getMessage());
        verify(productRepository, times(1)).findById(999L);
    }

    @Test
    void getAllProducts_ShouldReturnAllProducts() {
        // Given
        List<Product> products = Arrays.asList(
                Product.builder().id(1L).title("Laptop").description("Desc1").price(new BigDecimal("1500")).stock(10).categoryId(1L).build(),
                Product.builder().id(2L).title("Mouse").description("Desc2").price(new BigDecimal("25")).stock(50).categoryId(1L).build()
        );

        when(productRepository.findAll()).thenReturn(products);

        // When
        List<Product> result = productService.getAllProducts();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Laptop", result.get(0).getTitle());
        assertEquals("Mouse", result.get(1).getTitle());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void patchProduct_ShouldUpdateOnlyProvidedFields() {
        // Given
        Product existingProduct = Product.builder()
                .id(1L)
                .title("Laptop")
                .description("Old description")
                .price(new BigDecimal("1500.00"))
                .stock(10)
                .categoryId(1L)
                .build();

        ProductPatchRequest request = new ProductPatchRequest();
        request.setStock(20);

        Product updatedProduct = Product.builder()
                .id(1L)
                .title("Laptop")
                .description("Old description")
                .price(new BigDecimal("1500.00"))
                .stock(20)
                .categoryId(1L)
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        // When
        Product result = productService.patchProduct(1L, request);

        // Then
        assertNotNull(result);
        assertEquals(20, result.getStock());
        assertEquals("Laptop", result.getTitle()); // Unchanged
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void patchProduct_ShouldThrowException_WhenProductNotFound() {
        // Given
        ProductPatchRequest request = new ProductPatchRequest();
        request.setStock(20);

        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> productService.patchProduct(999L, request)
        );

        assertEquals("Product not found with id: 999", exception.getMessage());
        verify(productRepository, times(1)).findById(999L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void deleteProduct_ShouldDeleteProduct_WhenProductExists() {
        // Given
        Product product = Product.builder()
                .id(1L)
                .title("Laptop")
                .description("Desc")
                .price(new BigDecimal("1500"))
                .stock(10)
                .categoryId(1L)
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        doNothing().when(productRepository).deleteById(1L);

        // When
        productService.deleteProduct(1L);

        // Then
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteProduct_ShouldThrowException_WhenProductNotFound() {
        // Given
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> productService.deleteProduct(999L)
        );

        assertEquals("Product not found with id: 999", exception.getMessage());
        verify(productRepository, times(1)).findById(999L);
        verify(productRepository, never()).deleteById(any());
    }
}

