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

import static com.florian.tpfinal_quality.product.domain.ProductFakes.createProduct;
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

        Product savedProduct = createProduct(1L, "Laptop", "High performance laptop", new BigDecimal("1500.00"), 1L, 10);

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
        Product product = createProduct(1L, "Laptop", "High performance laptop", new BigDecimal("1500.00"), 1L, 10);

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
        List<Product> products = List.of(
                createProduct(1L, "Laptop", "Desc1", new BigDecimal("1500"), 1L, 10),
                createProduct(2L, "Mouse", "Desc2", new BigDecimal("25"), 1L, 10)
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
        Product existingProduct = createProduct(1L, "Laptop", "Old description", new BigDecimal("1500.00"), 1L, 10);
        Product updatedProduct = createProduct(1L, "Laptop", "Old description", new BigDecimal("1500.00"), 1L, 20);

        ProductPatchRequest request = new ProductPatchRequest();
        request.setStock(20);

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
        Product product = createProduct(1L, "Laptop", "Desc", new BigDecimal("1500"), 1L, 10);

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
