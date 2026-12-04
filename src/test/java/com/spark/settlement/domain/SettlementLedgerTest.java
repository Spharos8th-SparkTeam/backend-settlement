package com.spark.settlement.domain;

import com.spark.settlement.application.FeePolicy;
import com.spark.settlement.application.SettlementDraft;
import com.spark.settlement.application.TradeCanceled;
import com.spark.settlement.application.TradeConfirmed;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SettlementLedgerTest {

    @Test
    void membershipFeeIsSixPercentAndDueInOneHour() {
        Instant confirmedAt = Instant.parse("2026-12-04T00:00:00Z");
        SettlementDraft draft = SettlementLedger.sellerPayout(confirmed(confirmedAt, true), new FeePolicy(2L, "MEMBERSHIP", new BigDecimal("6.00")));

        assertThat(draft.feeAmount()).isEqualByComparingTo("6.00");
        assertThat(draft.netAmount()).isEqualByComparingTo("94.00");
        assertThat(draft.dueAt()).isEqualTo(confirmedAt.plusSeconds(3600));
        assertThat(draft.settlementType()).isEqualTo("SELLER_PAYOUT");
    }

    @Test
    void standardFeeRoundsHalfUp() {
        TradeConfirmed event = new TradeConfirmed("evt", java.util.UUID.randomUUID(), java.util.UUID.randomUUID(),
                new BigDecimal("10.05"), false, Instant.parse("2026-12-04T00:00:00Z"),
                "HONG", "BANK", "000", "cipher", "key-1");
        SettlementDraft draft = SettlementLedger.sellerPayout(event, new FeePolicy(1L, "STANDARD", new BigDecimal("10.00")));

        assertThat(draft.feeAmount()).isEqualByComparingTo("1.01");
        assertThat(draft.netAmount()).isEqualByComparingTo("9.04");
    }

    @Test
    void buyerRefundKeepsTheFullAmount() {
        Instant canceledAt = Instant.parse("2026-12-04T03:00:00Z");
        TradeCanceled event = new TradeCanceled("evt-1", UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("50.00"),
                true, canceledAt, "HONG", "BANK", "000", "cipher", "key-1");

        SettlementDraft draft = SettlementLedger.buyerRefund(event, new FeePolicy(1L, "STANDARD", new BigDecimal("10.00")));

        assertThat(draft.feeAmount()).isEqualByComparingTo("0.00");
        assertThat(draft.netAmount()).isEqualByComparingTo("50.00");
        assertThat(draft.dueAt()).isEqualTo(canceledAt.plusSeconds(3600));
    }

    private static TradeConfirmed confirmed(Instant confirmedAt, boolean membership) {
        return new TradeConfirmed("evt", UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("100.00"),
                membership, confirmedAt, "HONG", "BANK", "000", "cipher", "key-1");
    }
}
