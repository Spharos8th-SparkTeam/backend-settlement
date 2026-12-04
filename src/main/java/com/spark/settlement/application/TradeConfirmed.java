package com.spark.settlement.application;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TradeConfirmed(
        String eventId,
        UUID tradeUuid,
        UUID payeeUuid,
        BigDecimal grossAmount,
        boolean membershipApplied,
        Instant confirmedAt,
        String holderName,
        String bankName,
        String bankCode,
        String accountNumberCipher,
        String encryptionKeyId) {
}
