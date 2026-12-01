package com.example.emissionsCalculator.controller.airQualityStation;

import com.example.emissionsCalculator.service.airQualityStation.AirQualityStationIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <b>What it is:</b> REST controller for the Air Quality module.
 * <b>What it is for:</b> Exposing the POST /api/air-quality-stations/sync endpoint in the application ecosystem.
 */
@RestController
@RequestMapping("/api/air-quality-stations")
@RequiredArgsConstructor
public class AirQualityStationIngestionController {

    private final AirQualityStationIngestionService service;

    /**
     * <b>What it is:</b> Trigger endpoint for station synchronisation.
     * <b>What it is for:</b> Running manual/scheduled ingestion of LAQN station metadata.
     */
    @PostMapping("/sync")
    public ResponseEntity<String> syncStations() {
        try {
            int totalProcessed = service.syncStations();
            return ResponseEntity.ok("Synchronisation of stations completed! " + totalProcessed + " stations processed.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error during synchronisation: " + e.getMessage());
        }
    }
}