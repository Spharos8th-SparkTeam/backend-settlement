package com.spark.settlement.application;

import com.spark.settlement.common.error.BusinessException;
import com.spark.settlement.common.error.ErrorCode;
import com.spark.settlement.domain.SettlementLedger;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class SettlementService {

    private final FeePolicyLookup fees;
    private final SettlementStore store;

    public SettlementService(FeePolicyLookup fees, SettlementStore store) {
        this.fees = fees;
        this.store = store;
    }

    public SettlementDraft openSellerPayout(TradeConfirmed event) {
        try {
            FeePolicy policy = fees.current(event.membershipApplied());
            return store.insert(SettlementLedger.sellerPayout(event, policy), event.eventId(), "TradeConfirmed");
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
    }

    public SettlementDraft openBuyerRefund(TradeCanceled event) {
        if (!event.paid()) {
            return null;
        }
        try {
            FeePolicy anchor = fees.current(false);
            return store.insert(SettlementLedger.buyerRefund(event, anchor), event.eventId(), "TradeCanceled");
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
    }

    public SettlementDraft get(UUID settlementUuid, UUID memberUuid) {
        SettlementDraft draft = store.findByUuid(settlementUuid)
                .orElseThrow(() -> new BusinessException(ErrorCode.SETTLEMENT_NOT_FOUND));
        if (!draft.payeeUuid().equals(memberUuid)) {
            throw new BusinessException(ErrorCode.NOT_AUTHORIZED_OTHER);
        }
        return draft;
    }
}
