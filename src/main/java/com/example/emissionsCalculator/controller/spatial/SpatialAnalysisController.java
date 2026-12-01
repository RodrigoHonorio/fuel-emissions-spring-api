package com.example.emissionsCalculator.controller.spatial;

import com.example.emissionsCalculator.dto.spatial.HeatmapFeatureDTO;
import com.example.emissionsCalculator.dto.spatial.HotspotAnalysisResponseDTO;
import com.example.emissionsCalculator.dto.spatial.HotspotResponseDTO;
import com.example.emissionsCalculator.dto.spatial.PlumePointDTO;
import com.example.emissionsCalculator.service.spatial.SpatialAnalysisService;
import com.example.emissionsCalculator.service.spatial.SpatialHotspotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/spatial")
@RequiredArgsConstructor
public class SpatialAnalysisController {

    private final SpatialAnalysisService spatialAnalysisService;
    private final SpatialHotspotService spatialHotspotService;

    @GetMapping("/heatmap-data")
    public ResponseEntity<List<HeatmapFeatureDTO>> getHeatmapData() {
        return ResponseEntity.ok(spatialAnalysisService.getHeatmapData());
    }

    @GetMapping("/plume-dispersion")
    public ResponseEntity<List<PlumePointDTO>> getPlumeDispersion() {
        return ResponseEntity.ok(spatialAnalysisService.getPlumeDispersionData());
    }

    private static final String DEFAULT_MIN_LAT = "51.28";
    private static final String DEFAULT_MAX_LAT = "51.69";
    private static final String DEFAULT_MIN_LON = "-0.51";
    private static final String DEFAULT_MAX_LON = "0.33";
    private static final String DEFAULT_GRID_SIZE = "0.01";
    private static final String DEFAULT_THRESHOLD = "5.0";

    @GetMapping("/hotspots")
    public ResponseEntity<HotspotAnalysisResponseDTO> getHotspots(
            @RequestParam(defaultValue = DEFAULT_MIN_LAT) double minLat,
            @RequestParam(defaultValue = DEFAULT_MAX_LAT) double maxLat,
            @RequestParam(defaultValue = DEFAULT_MIN_LON) double minLon,
            @RequestParam(defaultValue = DEFAULT_MAX_LON) double maxLon,
            @RequestParam(defaultValue = DEFAULT_GRID_SIZE) double gridSize,
            @RequestParam(defaultValue = DEFAULT_THRESHOLD) double threshold
    ) {
        HotspotAnalysisResponseDTO result = spatialAnalysisService.analyzeHotspots(
                minLat, maxLat, minLon, maxLon, gridSize, threshold
        );
        return ResponseEntity.ok(result);
    }

    @GetMapping("/hotspots-db")
    public ResponseEntity<List<HotspotResponseDTO>> getHotspotsFromDb() {
        return ResponseEntity.ok(spatialHotspotService.getAllHotspotsFromDb());
    }
}