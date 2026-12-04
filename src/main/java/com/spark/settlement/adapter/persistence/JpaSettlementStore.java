package com.spark.settlement.adapter.persistence;

import com.spark.settlement.application.SettlementDraft;
import com.spark.settlement.application.SettlementStore;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaSettlementStore implements SettlementStore {

    private final SettlementJpaRepository settlements;
    private final ProcessedEventJpaRepository processed;
    private final OutboxEventJpaRepository outbox;
    private final TransactionTemplate transaction;

    public JpaSettlementStore(SettlementJpaRepository settlements, ProcessedEventJpaRepository processed,
                              OutboxEventJpaRepository outbox, PlatformTransactionManager manager) {
        this.settlements = settlements;
        this.processed = processed;
        this.outbox = outbox;
        this.transaction = new TransactionTemplate(manager);
    }

    @Override
    public Optional<SettlementDraft> findByUuid(UUID settlementUuid) {
        return settlements.findBySettlementUuid(settlementUuid.toString()).map(this::toDraft);
    }

    @Override
    public SettlementDraft insert(SettlementDraft draft, String eventId, String eventType) {
        try {
            return transaction.execute(status -> insertInTransaction(draft, eventId, eventType));
        } catch (DataIntegrityViolationException exception) {
            return settlements.findByIdempotencyKey(draft.idempotencyKey()).map(this::toDraft)
                    .orElseThrow(() -> exception);
        }
    }

    private SettlementDraft insertInTransaction(SettlementDraft draft, String eventId, String eventType) {
        Optional<SettlementEntity> existing = settlements.findByIdempotencyKey(draft.idempotencyKey());
        if (existing.isPresent() || processed.existsById(eventId)) {
            return existing.map(this::toDraft)
                    .or(() -> settlements.findByIdempotencyKey(draft.idempotencyKey()).map(this::toDraft))
                    .orElseThrow(() -> new IllegalStateException("이미 처리한 정산 이벤트의 행이 없습니다."));
        }
        SettlementEntity entity = new SettlementEntity();
        entity.apply(
                draft.settlementUuid().toString(),
                draft.tradeUuid().toString(),
                draft.payeeUuid().toString(),
                draft.settlementType(),
                draft.grossAmount(),
                draft.feeAmount(),
                draft.netAmount(),
                draft.feePolicyId(),
                draft.feeRatePercent(),
                draft.holderName(),
                draft.bankName(),
                draft.bankCode(),
                draft.accountNumberCipher(),
                draft.encryptionKeyId(),
                draft.idempotencyKey(),
                LocalDateTime.ofInstant(draft.dueAt(), ZoneOffset.UTC),
                LocalDateTime.ofInstant(draft.requestedAt(), ZoneOffset.UTC));
        SettlementEntity saved = settlements.save(entity);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        processed.save(new ProcessedEventEntity(eventId, eventType, now));
        outbox.save(new OutboxEventEntity(UUID.randomUUID().toString(), saved.getSettlementUuid(),
                "SettlementRequested", "{\"settlementUuid\":\"" + saved.getSettlementUuid() + "\"}", now));
        return toDraft(saved);
    }

    private SettlementDraft toDraft(SettlementEntity entity) {
        return new SettlementDraft(
                UUID.fromString(entity.getSettlementUuid()),
                UUID.fromString(entity.getTradeUuid()),
                UUID.fromString(entity.getPayeeUuid()),
                entity.getSettlementType(),
                entity.getGrossAmount(),
                entity.getFeeAmount(),
                entity.getNetAmount(),
                entity.getFeePolicyId(),
                entity.getFeeRatePercent(),
                entity.getHolderName(),
                entity.getBankName(),
                entity.getBankCode(),
                entity.getAccountNumberCipher(),
                entity.getEncryptionKeyId(),
                entity.getIdempotencyKey(),
                entity.getDueAt().toInstant(ZoneOffset.UTC),
                entity.getRequestedAt().toInstant(ZoneOffset.UTC));
    }
}
