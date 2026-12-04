package com.spark.settlement.adapter.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SettlementJpaRepository extends JpaRepository<SettlementEntity, Long> {
    Optional<SettlementEntity> findBySettlementUuid(String settlementUuid);
    Optional<SettlementEntity> findByIdempotencyKey(String idempotencyKey);
}
