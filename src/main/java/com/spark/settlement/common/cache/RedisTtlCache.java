package com.spark.settlement.common.cache;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.function.Supplier;

@Component
@ConditionalOnProperty(name = "respark.cache", havingValue = "redis")
public class RedisTtlCache implements TtlCache {

    private final StringRedisTemplate redis;

    public RedisTtlCache(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public String get(String key, Duration ttl, Supplier<String> loader) {
        String cached = redis.opsForValue().get(key);
        if (cached != null) {
            return cached;
        }
        String loaded = loader.get();
        redis.opsForValue().set(key, loaded, ttl);
        return loaded;
    }

    @Override
    public void evict(String key) {
        redis.delete(key);
    }
}
