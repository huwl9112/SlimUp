package com.slimup.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 缓存配置
 * 当Redis不可用时，提供内存缓存替代
 */
@Configuration
public class CacheConfig {

    private static final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

    /**
     * 简单内存缓存服务，当Redis不可用时使用
     */
    @Bean
    @ConditionalOnMissingBean(StringRedisTemplate.class)
    public MemoryCacheService memoryCacheService() {
        return new MemoryCacheService();
    }

    public static class MemoryCacheService {
        
        public void set(String key, String value, long timeout, TimeUnit unit) {
            long expireAt = System.currentTimeMillis() + unit.toMillis(timeout);
            cache.put(key, new CacheEntry(value, expireAt));
        }

        public String get(String key) {
            CacheEntry entry = cache.get(key);
            if (entry == null) {
                return null;
            }
            if (System.currentTimeMillis() > entry.expireAt) {
                cache.remove(key);
                return null;
            }
            return entry.value;
        }

        public boolean setIfAbsent(String key, String value, long timeout, TimeUnit unit) {
            if (cache.containsKey(key)) {
                CacheEntry entry = cache.get(key);
                if (System.currentTimeMillis() <= entry.expireAt) {
                    return false;
                }
            }
            set(key, value, timeout, unit);
            return true;
        }

        public void delete(String key) {
            cache.remove(key);
        }

        public Long increment(String key) {
            CacheEntry entry = cache.get(key);
            long newValue;
            if (entry == null) {
                newValue = 1;
                cache.put(key, new CacheEntry(String.valueOf(newValue), Long.MAX_VALUE));
            } else {
                newValue = Long.parseLong(entry.value) + 1;
                cache.put(key, new CacheEntry(String.valueOf(newValue), entry.expireAt));
            }
            return newValue;
        }

        public void expire(String key, long timeout, TimeUnit unit) {
            CacheEntry entry = cache.get(key);
            if (entry != null) {
                long expireAt = System.currentTimeMillis() + unit.toMillis(timeout);
                cache.put(key, new CacheEntry(entry.value, expireAt));
            }
        }
    }

    private static class CacheEntry {
        final String value;
        final long expireAt;

        CacheEntry(String value, long expireAt) {
            this.value = value;
            this.expireAt = expireAt;
        }
    }
}
