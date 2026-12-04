package com.spark.settlement.adapter.persistence;

import com.spark.settlement.application.FeePolicy;
import com.spark.settlement.application.FeePolicyLookup;
import com.spark.settlement.common.cache.TtlCache;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Duration;

@Repository
public class JpaFeePolicyLookup implements FeePolicyLookup {

    private final FeePolicyJpaRepository policies;
    private final TtlCache cache;

    public JpaFeePolicyLookup(FeePolicyJpaRepository policies, TtlCache cache) {
        this.policies = policies;
        this.cache = cache;
    }

    @Override
    public FeePolicy current(boolean membershipApplied) {
        String code = membershipApplied ? "MEMBERSHIP" : "STANDARD";
        String cached = cache.get("settlement:fee:" + code, Duration.ofMinutes(10), () -> {
            FeePolicyEntity entity = policies.findByPolicyCode(code)
                    .orElseThrow(() -> new IllegalStateException("수수료 기준정보가 없습니다."));
            return entity.getId() + "|" + entity.getRatePercent().toPlainString();
        });
        String[] parts = cached.split("\\|", 2);
        return new FeePolicy(Long.parseLong(parts[0]), code, new BigDecimal(parts[1]));
    }
}
