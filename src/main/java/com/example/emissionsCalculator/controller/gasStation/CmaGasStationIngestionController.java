package com.example.emissionsCalculator.controller.gasStation;

import com.example.emissionsCalculator.service.gasStation.CmaGasStationIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <b>What it is:</b> REST controller for synchronising CMA stations.
 * <b>What it is for:</b> Exposing a parameterless POST endpoint in Swagger for synchronising government CMA data.
 * <b>Where it came from:</b> Spring MVC / OpenAPI Swagger UI.
 */
@RestController
@RequestMapping("/api/cma-gas-stations")
@RequiredArgsConstructor
public class CmaGasStationIngestionController {

    /** CMA ingestion service. */
    private final CmaGasStationIngestionService service;

    /**
     * <b>What it is:</b> CMA synchronisation endpoint.
     * <b>What it is for:</b> Triggering processing and returning a standardised success/error message.
     * <b>Where it came from:</b> HTTP POST call to the `/api/cma-gas-stations/sync` path.
     *
     * @return ResponseEntity with the operation status message.
     */
    @PostMapping("/sync")
    public ResponseEntity<String> syncStations() {
        try {
            int count = service.syncCmaGasStations();
            return ResponseEntity.ok("CMA synchronisation completed successfully! " + count + " stations saved in the database.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error while synchronising CMA data: " + e.getMessage());
        }
    }
}