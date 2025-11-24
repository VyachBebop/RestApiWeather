package com.example.restapiweather.service;

import com.example.restapiweather.model.WeatherResponse;

import java.util.HashMap;
import java.util.Map;

public class WeatherCacheService {

    private final long TTL = 300000; // 5 мин
    private final Map<String, CachedItem> cache = new HashMap<>();

    private static class CachedItem {
        WeatherResponse data;
        long time;

        CachedItem(WeatherResponse data) {
            this.data = data;
            this.time = System.currentTimeMillis();
        }
    }

    // Сохранить в кеш
    public void put(String key, WeatherResponse data) {
        cache.put(key, new CachedItem(data));
    }

    // Получить из кеша
    public WeatherResponse get(String key) {
        CachedItem item = cache.get(key);

        if (item == null) return null;

        if (System.currentTimeMillis() - item.time > TTL) {
            cache.remove(key);
            return null;
        }

        return item.data;
    }

    // Размер кеша
    public int size() {
        return cache.size();
    }

    // Очистить кеш
    public void clear() {
        cache.clear();
    }
}