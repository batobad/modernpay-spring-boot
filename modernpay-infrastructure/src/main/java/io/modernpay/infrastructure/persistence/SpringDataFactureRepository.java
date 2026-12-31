package io.modernpay.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataFactureRepository extends JpaRepository<FactureJpaEntity, String> {
}
