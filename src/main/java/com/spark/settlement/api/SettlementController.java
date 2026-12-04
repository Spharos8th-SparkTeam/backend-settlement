package com.spark.settlement.api;

import com.spark.settlement.application.SettlementDraft;
import com.spark.settlement.application.SettlementService;
import com.spark.settlement.common.auth.LoginMember;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/settlements")
public class SettlementController {

    private final SettlementService settlements;
    private final LoginMember loginMember;

    public SettlementController(SettlementService settlements, LoginMember loginMember) {
        this.settlements = settlements;
        this.loginMember = loginMember;
    }

    @GetMapping("/{settlementId}")
    public SettlementDraft get(@PathVariable UUID settlementId) {
        return settlements.get(settlementId, loginMember.currentMemberId());
    }
}
