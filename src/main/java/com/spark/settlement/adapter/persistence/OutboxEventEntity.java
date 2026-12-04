package com.spark.settlement.adapter.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "outbox_event")
public class OutboxEventEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "event_id", nullable = false, length = 36)
    private String eventId;
    @Column(name = "aggregate_type", nullable = false, length = 40)
    private String aggregateType;
    @Column(name = "aggregate_uuid", nullable = false, length = 36)
    private String aggregateUuid;
    @Column(name = "event_type", nullable = false, length = 80)
    private String eventType;
    @Column(name = "payload", nullable = false, columnDefinition = "json")
    private String payload;
    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;
    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    protected OutboxEventEntity() {
    }

    public OutboxEventEntity(String eventId, String aggregateUuid, String eventType, String payload, LocalDateTime occurredAt) {
        this.eventId = eventId;
        this.aggregateType = "SETTLEMENT";
        this.aggregateUuid = aggregateUuid;
        this.eventType = eventType;
        this.payload = payload;
        this.occurredAt = occurredAt;
    }
}
