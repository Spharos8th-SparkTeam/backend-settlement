package com.spark.settlement.adapter.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FeePolicyJpaRepository extends JpaRepository<FeePolicyEntity, Long> {
    Optional<FeePolicyEntity> findByPolicyCode(String policyCode);
}
