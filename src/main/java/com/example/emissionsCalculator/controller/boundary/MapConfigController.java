package com.example.emissionsCalculator.controller.boundary;

import com.example.emissionsCalculator.enums.boundary.MapLayer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

/**
 * <b>What it is:</b> REST controller for providing visual map configuration.
 * <b>What it is for:</b> Exposing the GET /api/maps/layers endpoint so the frontend can dynamically list the available maps.
 */
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/maps")
public class MapConfigController {

    public record MapLayerDTO(String id, String name, String urlTemplate, String attribution, int maxZoom) {}

    @GetMapping("/layers")
    public ResponseEntity<List<MapLayerDTO>> getAvailableLayers() {
        List<MapLayerDTO> layers = Arrays.stream(MapLayer.values())
                .map(layer -> new MapLayerDTO(
                        layer.getId(),
                        layer.getName(),
                        layer.getUrlTemplate(),
                        layer.getAttribution(),
                        layer.getMaxZoom()
                ))
                .toList();

        return ResponseEntity.ok(layers);
    }
}