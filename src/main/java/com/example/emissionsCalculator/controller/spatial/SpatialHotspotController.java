package com.example.emissionsCalculator.controller.spatial;

import com.example.emissionsCalculator.dto.spatial.HotspotResponseDTO;
import com.example.emissionsCalculator.service.spatial.SpatialHotspotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hotspots")
@RequiredArgsConstructor
public class SpatialHotspotController {

    private final SpatialHotspotService spatialHotspotService;

    /**
     * Returns all hotspots detected in the system in DTO format.
     */
    @GetMapping
    public ResponseEntity<List<HotspotResponseDTO>> getAllHotspots() {
        List<HotspotResponseDTO> hotspots = spatialHotspotService.getAllHotspotsFromDb();
        return ResponseEntity.ok(hotspots);
    }

    /**
     * Returns only the hotspots filtered by severity level (e.g. CRITICAL, WARNING, DANGER).
     */
    @GetMapping("/severity/{level}")
    public ResponseEntity<List<HotspotResponseDTO>> getHotspotsBySeverity(@PathVariable String level) {
        List<HotspotResponseDTO> hotspots = spatialHotspotService.getHotspotsBySeverity(level);
        return ResponseEntity.ok(hotspots);
    }

    /**
     * Returns the hotspots filtered by borough.
     */
    @GetMapping("/borough/{boroughCode}")
    public ResponseEntity<List<HotspotResponseDTO>> getHotspotsByBorough(@PathVariable String boroughCode) {
        List<HotspotResponseDTO> hotspots = spatialHotspotService.getHotspotsByBorough(boroughCode);
        return ResponseEntity.ok(hotspots);
    }

    /**
     * Endpoint for manually forcing the recalculation and saving of new spatial hotspots.
     */
    @PostMapping("/generate")
    public ResponseEntity<String> triggerHotspotGeneration() {
        try {
            int count = spatialHotspotService.generateAndSaveHotspots();
            return ResponseEntity.ok("Manual hotspot generation completed successfully! Total generated: " + count);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error generating hotspots: " + e.getMessage());
        }
    }
}