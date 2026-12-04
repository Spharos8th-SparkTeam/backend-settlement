package com.spark.settlement.application;

import java.math.BigDecimal;

public record FeePolicy(long id, String code, BigDecimal ratePercent) {
}
