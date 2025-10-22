package com.florian.tpfinal_quality.product.api;

import com.florian.tpfinal_quality.product.domain.Product;
import com.florian.tpfinal_quality.product.api.dto.ProductPatchRequest;
import com.florian.tpfinal_quality.product.api.dto.ProductRequest;
import com.florian.tpfinal_quality.product.domain.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Product> create(@Valid @RequestBody ProductRequest request) {
        log.info("CREATION PRODUCT: {}", request);
        final var product = productService.createProduct(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(product.getId())
                .toUri();
        return ResponseEntity.created(location).body(product);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getById(@PathVariable Long id) {
        log.info("GET PRODUCT BY ID: {}", id);
        final var product = productService.getProduct(id);
        return ResponseEntity.ok().body(product);
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAll() {
        log.info("GET ALL PRODUCTS");
        final var listProducts = productService.getAllProducts();
        return ResponseEntity.ok().body(listProducts);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Product> patch(@PathVariable Long id,
                         @Valid @RequestBody ProductPatchRequest request) {
        log.info("PATCH PRODUCT ID: {}, DATA: {}", id, request);
        final var product = productService.getProduct(id);
        return ResponseEntity.ok().body(product);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        log.info("DELETE PRODUCT ID: {}", id);
        productService.deleteProduct(id);
    }

}
