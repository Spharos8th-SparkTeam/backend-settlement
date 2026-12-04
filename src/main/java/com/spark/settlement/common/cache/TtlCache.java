package com.spark.settlement.common.cache;

import java.time.Duration;
import java.util.function.Supplier;

public interface TtlCache {

    String get(String key, Duration ttl, Supplier<String> loader);

    void evict(String key);
}
