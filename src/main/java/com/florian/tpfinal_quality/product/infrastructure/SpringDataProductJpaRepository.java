package com.florian.tpfinal_quality.product.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataProductJpaRepository extends JpaRepository<ProductEntity, Long> {
}