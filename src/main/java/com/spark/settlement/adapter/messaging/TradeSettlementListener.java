package com.spark.settlement.adapter.messaging;

import com.spark.settlement.application.SettlementService;
import com.spark.settlement.application.TradeCanceled;
import com.spark.settlement.application.TradeConfirmed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Component
public class TradeSettlementListener {

    private static final Logger log = LoggerFactory.getLogger(TradeSettlementListener.class);
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final SettlementService settlements;

    public TradeSettlementListener(SettlementService settlements) {
        this.settlements = settlements;
    }

    @KafkaListener(topics = "trade.events", groupId = "backend-settlement",
            autoStartup = "${respark.kafka.listener.auto-startup:false}")
    public void onTradeEvent(String payload) {
        JsonNode node = mapper.readTree(payload);
        String type = text(node, "eventType");
        if ("TradeConfirmed".equals(type)) {
            settlements.openSellerPayout(new TradeConfirmed(
                    text(node, "eventId"),
                    uuid(node, "tradeUuid"),
                    uuid(node, "payeeUuid"),
                    new BigDecimal(text(node, "grossAmount")),
                    node.path("membershipApplied").asBoolean(false),
                    Instant.parse(text(node, "confirmedAt")),
                    text(node, "holderName"),
                    text(node, "bankName"),
                    text(node, "bankCode"),
                    text(node, "accountNumberCipher"),
                    text(node, "encryptionKeyId")));
            return;
        }
        if ("TradeCanceled".equals(type)) {
            settlements.openBuyerRefund(new TradeCanceled(
                    text(node, "eventId"),
                    uuid(node, "tradeUuid"),
                    uuid(node, "payeeUuid"),
                    new BigDecimal(text(node, "grossAmount")),
                    node.path("paid").asBoolean(false),
                    Instant.parse(text(node, "canceledAt")),
                    text(node, "holderName"),
                    text(node, "bankName"),
                    text(node, "bankCode"),
                    text(node, "accountNumberCipher"),
                    text(node, "encryptionKeyId")));
            return;
        }
        log.debug("정산이 소비하지 않는 이벤트 type={}", type);
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull() || value.asString().isBlank()) {
            throw new IllegalArgumentException(field + "이 없습니다.");
        }
        return value.asString();
    }

    private static UUID uuid(JsonNode node, String field) {
        return UUID.fromString(text(node, field));
    }
}
