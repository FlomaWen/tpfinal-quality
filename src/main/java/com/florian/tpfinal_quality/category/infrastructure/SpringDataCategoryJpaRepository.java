package com.florian.tpfinal_quality.category.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataCategoryJpaRepository extends JpaRepository<CategoryEntity, Long> {
}

