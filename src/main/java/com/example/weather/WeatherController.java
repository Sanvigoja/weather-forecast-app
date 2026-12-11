package com.example.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    @Value("${weather.api.url:https://api.open-meteo.com/v1/forecast}")
    private String apiUrl;

    @GetMapping
    public Map<String, Object> getWeather(
            @RequestParam(defaultValue = "21.1458") double lat,
            @RequestParam(defaultValue = "79.0882") double lon) {

        Map<String, Object> result = new LinkedHashMap<>();
        try {
            String url = apiUrl
                    + "?latitude=" + lat
                    + "&longitude=" + lon
                    + "&current=temperature_2m,relative_humidity_2m"
                    + "&daily=temperature_2m_max,temperature_2m_min"
                    + "&forecast_days=5&timezone=auto";

            RestTemplate restTemplate = new RestTemplate();
            String jsonResponse = restTemplate.getForObject(url, String.class);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(jsonResponse);
            JsonNode current = root.path("current");
            JsonNode daily = root.path("daily");

            result.put("currentTemp", current.path("temperature_2m").asDouble());
            result.put("humidity", current.path("relative_humidity_2m").asInt());

            List<Map<String, Object>> forecast = new ArrayList<>();
            for (int i = 0; i < daily.path("time").size(); i++) {
                Map<String, Object> day = new LinkedHashMap<>();
                day.put("date", daily.path("time").get(i).asText());
                day.put("maxTemp", daily.path("temperature_2m_max").get(i).asDouble());
                day.put("minTemp", daily.path("temperature_2m_min").get(i).asDouble());
                forecast.add(day);
            }
            result.put("forecast", forecast);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("error", e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        return result;
    }
}