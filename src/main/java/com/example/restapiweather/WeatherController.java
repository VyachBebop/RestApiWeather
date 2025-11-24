package com.example.restapiweather;

import com.example.restapiweather.model.WeatherApiResponse;
import com.example.restapiweather.model.WeatherResponse;
import com.example.restapiweather.service.WeatherCacheService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final String API_KEY = "3d39b6317b62452b81bc02fd704c87a4";

    private final WeatherCacheService cacheService = new WeatherCacheService();

    @GetMapping
    public ResponseEntity<?> getWeather(@RequestParam String city) {

        String key = "weather_" + city.toLowerCase();

        // взять из кеша
        WeatherResponse cached = cacheService.get(key);

        if (cached != null) {
            System.out.println("Запрос из КЕША");
            return ResponseEntity.ok(cached);
        }

        // если нет — из api
        System.out.println("Запрос из API");

        RestTemplate restTemplate = new RestTemplate();

        String url = "https://api.openweathermap.org/data/2.5/weather" +
                "?q=" + city +
                "&appid=" + API_KEY +
                "&units=metric";

        try {
            WeatherApiResponse api = restTemplate.getForObject(url, WeatherApiResponse.class);
            WeatherResponse response = new WeatherResponse();

            response.city = api.name;
            response.temperature = api.main.temp;
            response.description = api.weather.get(0).description;
            response.humidity = api.main.humidity;
            response.windSpeed = api.wind.speed;
            response.icon = api.weather.get(0).icon;

            // сохр в кеш
            cacheService.put(key, response);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(404).body("Город не найден или ошибка API");
        }
    }

    // Статистика кеша
    @GetMapping("/cache/stats")
    public ResponseEntity<?> stats() {
        return ResponseEntity.ok("Размер кеша: " + cacheService.size());
    }

    // Очистка кеша
    @PostMapping("/cache/clear")
    public ResponseEntity<?> clear() {
        cacheService.clear();
        return ResponseEntity.ok("Кеш очищен");
    }
}