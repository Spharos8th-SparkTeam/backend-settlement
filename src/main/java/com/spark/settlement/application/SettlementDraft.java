package com.spark.settlement.application;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SettlementDraft(
        UUID settlementUuid,
        UUID tradeUuid,
        UUID payeeUuid,
        String settlementType,
        BigDecimal grossAmount,
        BigDecimal feeAmount,
        BigDecimal netAmount,
        long feePolicyId,
        BigDecimal feeRatePercent,
        String holderName,
        String bankName,
        String bankCode,
        String accountNumberCipher,
        String encryptionKeyId,
        String idempotencyKey,
        Instant dueAt,
        Instant requestedAt) {
}
