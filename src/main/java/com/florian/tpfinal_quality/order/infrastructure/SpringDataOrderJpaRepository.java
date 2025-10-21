package com.florian.tpfinal_quality.order.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataOrderJpaRepository extends JpaRepository<OrderEntity, Long> {
}

