package com.florian.tpfinal_quality.product.domain;

import com.florian.tpfinal_quality.product.api.dto.ProductPatchRequest;
import com.florian.tpfinal_quality.product.api.dto.ProductRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public Product createProduct(ProductRequest request) {

        final var newProduct = Product.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .price(request.getPrice())
                .promoPrice(request.getPromoPrice())
                .stock(request.getStock())
                .categoryId(request.getCategoryId())
                .build();

        return productRepository.save(newProduct);
    }

    public Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional
    public Product patchProduct(Long id, ProductPatchRequest request) {
        final var existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));

        // On ne met à jour que les champs non null
        final var updatedProduct = Product.builder()
                .id(existingProduct.getId())
                .title(request.getTitle() != null ? request.getTitle() : existingProduct.getTitle())
                .description(request.getDescription() != null ? request.getDescription() : existingProduct.getDescription())
                .price(request.getPrice() != null ? request.getPrice() : existingProduct.getPrice())
                .promoPrice(request.getPromoPrice() != null ? request.getPromoPrice() : existingProduct.getPromoPrice())
                .stock(request.getStock() != null ? request.getStock() : existingProduct.getStock())
                .categoryId(request.getCategoryId() != null ? request.getCategoryId() : existingProduct.getCategoryId())
                .build();

        return productRepository.save(updatedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.findById(id).isPresent()) {
            throw new IllegalArgumentException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }
}
