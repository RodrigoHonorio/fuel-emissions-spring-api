package com.example.emissionsCalculator.controller.gasStation;

import com.example.emissionsCalculator.service.gasStation.OsmGasStationIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <b>What it is:</b> REST controller for synchronising OpenStreetMap (OSM) stations.
 * <b>What it is for:</b> Exposing a clean parameterless POST endpoint in Swagger for synchronising London stations.
 * <b>Where it came from:</b> Spring MVC / OpenAPI Swagger UI.
 */
@RestController
@RequestMapping("/api/gas-stations")
@RequiredArgsConstructor
public class OsmGasStationIngestionController {

    /** OpenStreetMap ingestion service. */
    private final OsmGasStationIngestionService service;

    /**
     * <b>What it is:</b> London synchronisation endpoint.
     * <b>What it is for:</b> Triggering the Overpass API search by bounding box in London without requesting parameters in Swagger.
     * <b>Where it came from:</b> HTTP POST call to the `/api/gas-stations/sync` path.
     *
     * @return ResponseEntity with the count of London stations saved.
     */
    @PostMapping("/sync")
    public ResponseEntity<String> syncStations() {
        try {
            int count = service.syncOsmGasStationsForLondon();
            return ResponseEntity.ok("Synchronisation completed successfully! " + count + " London stations saved in the database.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error while synchronising: " + e.getMessage());
        }
    }
}
