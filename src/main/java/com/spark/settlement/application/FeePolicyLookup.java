package com.spark.settlement.application;

public interface FeePolicyLookup {
    FeePolicy current(boolean membershipApplied);
}
