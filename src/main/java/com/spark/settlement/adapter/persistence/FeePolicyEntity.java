package com.spark.settlement.adapter.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "fee_policy")
public class FeePolicyEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "policy_code", nullable = false, length = 30)
    private String policyCode;
    @Column(name = "rate_percent", nullable = false)
    private BigDecimal ratePercent;

    protected FeePolicyEntity() {
    }

    public Long getId() { return id; }
    public String getPolicyCode() { return policyCode; }
    public BigDecimal getRatePercent() { return ratePercent; }
}
