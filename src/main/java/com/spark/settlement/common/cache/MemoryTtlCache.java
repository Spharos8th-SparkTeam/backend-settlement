package com.spark.settlement.common.cache;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Component
@ConditionalOnProperty(name = "respark.cache", havingValue = "local", matchIfMissing = true)
public class MemoryTtlCache implements TtlCache {

    private final Map<String, Entry> values = new ConcurrentHashMap<>();

    @Override
    public String get(String key, Duration ttl, Supplier<String> loader) {
        Instant now = Instant.now();
        Entry current = values.get(key);
        if (current != null && current.expiresAt.isAfter(now)) {
            return current.value;
        }
        String loaded = loader.get();
        values.put(key, new Entry(loaded, now.plus(ttl)));
        return loaded;
    }

    @Override
    public void evict(String key) {
        values.remove(key);
    }

    private record Entry(String value, Instant expiresAt) {
    }
}
