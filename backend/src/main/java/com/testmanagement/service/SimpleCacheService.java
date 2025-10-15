package com.testmanagement.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 简单的内存缓存服务
 * MVP 版本，完全独立于 Redis
 */
@Service("cacheService")
public class SimpleCacheService {

    // 内存缓存
    private final ConcurrentHashMap<String, CacheEntry> memoryCache = new ConcurrentHashMap<>();

    /**
     * 缓存条目
     */
    private static class CacheEntry {
        private final Object value;
        private final long expiryTime;

        public CacheEntry(Object value, long ttlMillis) {
            this.value = value;
            this.expiryTime = System.currentTimeMillis() + ttlMillis;
        }

        public Object getValue() {
            return value;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }

    /**
     * 缓存数据
     */
    public void put(String key, Object value, long timeout, TimeUnit timeUnit) {
        long ttlMillis = timeUnit.toMillis(timeout);
        memoryCache.put(key, new CacheEntry(value, ttlMillis));
    }

    /**
     * 获取缓存数据
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        CacheEntry entry = memoryCache.get(key);
        if (entry == null) {
            return null;
        }

        if (entry.isExpired()) {
            memoryCache.remove(key);
            return null;
        }

        Object value = entry.getValue();
        return value != null && type.isInstance(value) ? (T) value : null;
    }

    /**
     * 删除缓存
     */
    public void evict(String key) {
        memoryCache.remove(key);
    }

    /**
     * 清空所有缓存
     */
    public void clear() {
        memoryCache.clear();
    }

    /**
     * 获取缓存类型信息
     */
    public String getCacheType() {
        return "Memory";
    }

    /**
     * 清理过期缓存
     */
    public void cleanupExpired() {
        memoryCache.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }

    /**
     * 获取缓存大小
     */
    public int size() {
        cleanupExpired();
        return memoryCache.size();
    }
}