package com.weatherapp.weatherbackend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/weather")
@CrossOrigin(origins = "*")
public class WeatherController {
    
    private static final String API_KEY = "30d268e81868bfc1d853aee9a1e5e7bd";
    private final RestTemplate restTemplate = new RestTemplate();
    
    public record WeatherResponse(double celsius, double fahrenheit, String condition) {}
    
    private WeatherResponse parseWeatherResponse(Map<?, ?> json) {
        try {
            if (json == null || json.get("main") == null) {
                throw new RuntimeException("Invalid response from OpenWeatherMap API");
            }
            
            Map<?, ?> main = (Map<?, ?>) json.get("main");
            double tempC = ((Number) main.get("temp")).doubleValue();
            double tempF = tempC * 9 / 5 + 32;
            
            List<?> weatherArr = (List<?>) json.get("weather");
            if (weatherArr == null || weatherArr.isEmpty()) {
                throw new RuntimeException("No weather data found");
            }
            
            Map<?, ?> w0 = (Map<?, ?>) weatherArr.get(0);
            String condition = String.valueOf(w0.get("main"));
            
            return new WeatherResponse(tempC, tempF, condition);
        } catch (Exception e) {
            throw new RuntimeException("Error parsing weather data: " + e.getMessage());
        }
    }
    
    @GetMapping("/{location}")
    public ResponseEntity<?> getWeather(@PathVariable String location) {
        try {
            String url = "https://api.openweathermap.org/data/2.5/weather?q="
                    + location + "&appid=" + API_KEY + "&units=metric";
            
            Map<?, ?> json = restTemplate.getForObject(url, Map.class);
            System.out.println("Weather API response for " + location + ": " + json);
            
            WeatherResponse response = parseWeatherResponse(json);
            return ResponseEntity.ok(response);
            
        } catch (RestClientException e) {
            System.err.println("Error calling OpenWeatherMap API: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error fetching weather data: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Server error: " + e.getMessage());
        }
    }
    
    @GetMapping("/coords")
    public ResponseEntity<?> getWeatherByCoords(@RequestParam double lat, @RequestParam double lon) {
        try {
            String url = "https://api.openweathermap.org/data/2.5/weather?lat="
                    + lat + "&lon=" + lon + "&appid=" + API_KEY + "&units=metric";
            
            Map<?, ?> json = restTemplate.getForObject(url, Map.class);
            System.out.println("Weather API response for coords " + lat + "," + lon + ": " + json);
            
            WeatherResponse response = parseWeatherResponse(json);
            return ResponseEntity.ok(response);
            
        } catch (RestClientException e) {
            System.err.println("Error calling OpenWeatherMap API: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error fetching weather data: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Server error: " + e.getMessage());
        }
    }
}