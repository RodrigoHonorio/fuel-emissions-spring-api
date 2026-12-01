package com.example.emissionsCalculator.controller.weather;

import com.example.emissionsCalculator.service.weather.WeatherIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <b>What it is:</b> REST controller for synchronising weather data.
 * <b>What it is for:</b> Exposing the POST endpoint to load and update the weather time series.
 * <b>Where it came from:</b> Spring MVC / Swagger UI.
 */
@RestController
@RequestMapping("/api/weather-forecast")
@RequiredArgsConstructor
public class WeatherIngestionController {

    private final WeatherIngestionService service;

    /**
     * <b>What it is:</b> Endpoint for triggering weather synchronisation.
     * <b>What it is for:</b> Downloading the next 384 hours of temperature and accumulating the history.
     *
     * @return ResponseEntity with the operation result message.
     */
    @PostMapping("/sync")
    public ResponseEntity<String> syncWeather() {
        try {
            int count = service.syncWeatherForecast();
            return ResponseEntity.ok("Weather synchronisation completed successfully! " + count + " hourly records updated/saved.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error while synchronising weather data: " + e.getMessage());
        }
    }
}