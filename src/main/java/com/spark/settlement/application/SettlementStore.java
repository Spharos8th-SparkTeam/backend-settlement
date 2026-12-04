package com.spark.settlement.application;

import java.util.Optional;
import java.util.UUID;

public interface SettlementStore {
    Optional<SettlementDraft> findByUuid(UUID settlementUuid);
    SettlementDraft insert(SettlementDraft draft, String eventId, String eventType);
}
