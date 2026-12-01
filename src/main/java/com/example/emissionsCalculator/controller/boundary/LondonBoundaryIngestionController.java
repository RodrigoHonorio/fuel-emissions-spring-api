package com.example.emissionsCalculator.controller.boundary;

import com.example.emissionsCalculator.service.boundary.LondonBoundaryIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <b>What it is:</b> REST controller for triggering the territorial data load.
 * <b>What it is for:</b> Exposing the POST /api/london-boundaries/sync endpoint to manually trigger synchronisation with the ONS.
 */
@RestController
@RequestMapping("/api/london-boundaries")
@RequiredArgsConstructor
public class LondonBoundaryIngestionController {

    private final LondonBoundaryIngestionService service;

    @PostMapping("/sync")
    public ResponseEntity<String> syncBoundaries() {
        try {
            int totalProcessed = service.syncLondonBoundaries();
            return ResponseEntity.ok("Boundary synchronisation completed! " + totalProcessed + " boroughs processed.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error during synchronisation: " + e.getMessage());
        }
    }
}