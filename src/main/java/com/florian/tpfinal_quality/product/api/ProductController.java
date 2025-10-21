package com.florian.tpfinal_quality.product.api;

import com.florian.tpfinal_quality.product.domain.Product;
import com.florian.tpfinal_quality.product.api.dto.ProductPatchRequest;
import com.florian.tpfinal_quality.product.api.dto.ProductRequest;
import com.florian.tpfinal_quality.product.domain.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody ProductRequest request) {
        log.info("CREATION PRODUCT: {}", request);
        return productService.createProduct(request);
    }

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) {
        log.info("GET PRODUCT BY ID: {}", id);
        return productService.getProduct(id);
    }

    @GetMapping
    public List<Product> getAll() {
        log.info("GET ALL PRODUCTS");
        return productService.getAllProducts();
    }

    @PatchMapping("/{id}")
    public Product patch(@PathVariable Long id,
                         @Valid @RequestBody ProductPatchRequest request) {
        log.info("PATCH PRODUCT ID: {}, DATA: {}", id, request);
        return productService.patchProduct(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        log.info("DELETE PRODUCT ID: {}", id);
        productService.deleteProduct(id);
    }

}
