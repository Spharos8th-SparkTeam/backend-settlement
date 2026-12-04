package com.spark.settlement.domain;

import com.spark.settlement.application.FeePolicy;
import com.spark.settlement.application.SettlementDraft;
import com.spark.settlement.application.TradeCanceled;
import com.spark.settlement.application.TradeConfirmed;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public final class SettlementLedger {

    private SettlementLedger() {
    }

    public static BigDecimal fee(BigDecimal gross, BigDecimal ratePercent) {
        BigDecimal amount = money(gross);
        BigDecimal rate = money(ratePercent);
        return amount.multiply(rate).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    public static SettlementDraft sellerPayout(TradeConfirmed event, FeePolicy policy) {
        requireText(event.holderName(), "예금주");
        requireText(event.bankName(), "은행");
        requireText(event.bankCode(), "은행코드");
        requireText(event.accountNumberCipher(), "계좌");
        BigDecimal gross = money(event.grossAmount());
        BigDecimal rate = money(policy.ratePercent());
        BigDecimal fee = fee(gross, rate);
        return new SettlementDraft(
                UUID.randomUUID(),
                event.tradeUuid(),
                event.payeeUuid(),
                "SELLER_PAYOUT",
                gross,
                fee,
                gross.subtract(fee),
                policy.id(),
                rate,
                event.holderName().trim(),
                event.bankName().trim(),
                event.bankCode().trim(),
                event.accountNumberCipher().trim(),
                event.encryptionKeyId().trim(),
                event.tradeUuid() + ":SELLER_PAYOUT",
                event.confirmedAt().plus(1, ChronoUnit.HOURS),
                event.confirmedAt());
    }

    public static SettlementDraft buyerRefund(TradeCanceled event, FeePolicy anchor) {
        BigDecimal gross = money(event.grossAmount());
        return new SettlementDraft(
                UUID.randomUUID(),
                event.tradeUuid(),
                event.payeeUuid(),
                "BUYER_REFUND",
                gross,
                new BigDecimal("0.00"),
                gross,
                anchor.id(),
                new BigDecimal("0.00"),
                event.holderName().trim(),
                event.bankName().trim(),
                event.bankCode().trim(),
                event.accountNumberCipher().trim(),
                event.encryptionKeyId().trim(),
                event.tradeUuid() + ":BUYER_REFUND",
                event.canceledAt().plus(1, ChronoUnit.HOURS),
                event.canceledAt());
    }

    private static BigDecimal money(BigDecimal value) {
        if (value == null || value.signum() < 0) {
            throw new IllegalArgumentException("금액은 0 이상이어야 합니다.");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private static void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + "이 없습니다.");
        }
    }
}
