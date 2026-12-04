package com.spark.settlement.adapter.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "settlement")
public class SettlementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "settlement_uuid", nullable = false, length = 36)
    private String settlementUuid;

    @Column(name = "trade_uuid", nullable = false, length = 36)
    private String tradeUuid;

    @Column(name = "payee_uuid", nullable = false, length = 36)
    private String payeeUuid;

    @Column(name = "settlement_type", nullable = false, length = 20)
    private String settlementType;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "gross_amount", nullable = false)
    private BigDecimal grossAmount;

    @Column(name = "fee_amount", nullable = false)
    private BigDecimal feeAmount;

    @Column(name = "net_amount", nullable = false)
    private BigDecimal netAmount;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode;

    @Column(name = "fee_policy_id", nullable = false)
    private Long feePolicyId;

    @Column(name = "fee_rate_percent", nullable = false)
    private BigDecimal feeRatePercent;

    @Column(name = "holder_name", nullable = false, length = 100)
    private String holderName;

    @Column(name = "bank_name", nullable = false, length = 100)
    private String bankName;

    @Column(name = "bank_code", nullable = false, length = 20)
    private String bankCode;

    @Column(name = "account_number_cipher", nullable = false, length = 512)
    private String accountNumberCipher;

    @Column(name = "encryption_key_id", nullable = false, length = 64)
    private String encryptionKeyId;

    @Column(name = "idempotency_key", nullable = false, length = 120)
    private String idempotencyKey;

    @Column(name = "due_at", nullable = false)
    private LocalDateTime dueAt;

    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;

    protected SettlementEntity() {
    }

    public Long getId() { return id; }
    public String getSettlementUuid() { return settlementUuid; }
    public String getTradeUuid() { return tradeUuid; }
    public String getPayeeUuid() { return payeeUuid; }
    public String getSettlementType() { return settlementType; }
    public BigDecimal getGrossAmount() { return grossAmount; }
    public BigDecimal getFeeAmount() { return feeAmount; }
    public BigDecimal getNetAmount() { return netAmount; }
    public Long getFeePolicyId() { return feePolicyId; }
    public BigDecimal getFeeRatePercent() { return feeRatePercent; }
    public String getHolderName() { return holderName; }
    public String getBankName() { return bankName; }
    public String getBankCode() { return bankCode; }
    public String getAccountNumberCipher() { return accountNumberCipher; }
    public String getEncryptionKeyId() { return encryptionKeyId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public LocalDateTime getDueAt() { return dueAt; }
    public LocalDateTime getRequestedAt() { return requestedAt; }

    public void apply(String settlementUuid, String tradeUuid, String payeeUuid, String settlementType,
                      BigDecimal grossAmount, BigDecimal feeAmount, BigDecimal netAmount, Long feePolicyId,
                      BigDecimal feeRatePercent, String holderName, String bankName, String bankCode,
                      String accountNumberCipher, String encryptionKeyId, String idempotencyKey,
                      LocalDateTime dueAt, LocalDateTime requestedAt) {
        this.settlementUuid = settlementUuid;
        this.tradeUuid = tradeUuid;
        this.payeeUuid = payeeUuid;
        this.settlementType = settlementType;
        this.status = "REQUESTED";
        this.grossAmount = grossAmount;
        this.feeAmount = feeAmount;
        this.netAmount = netAmount;
        this.currencyCode = "USD";
        this.feePolicyId = feePolicyId;
        this.feeRatePercent = feeRatePercent;
        this.holderName = holderName;
        this.bankName = bankName;
        this.bankCode = bankCode;
        this.accountNumberCipher = accountNumberCipher;
        this.encryptionKeyId = encryptionKeyId;
        this.idempotencyKey = idempotencyKey;
        this.dueAt = dueAt;
        this.requestedAt = requestedAt;
    }
}
