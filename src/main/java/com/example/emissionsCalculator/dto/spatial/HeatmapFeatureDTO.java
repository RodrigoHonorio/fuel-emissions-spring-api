package com.example.emissionsCalculator.dto.spatial;

/**
 * Represents a simplified intensity point for Heatmap rendering on the front end.
 */
public record HeatmapFeatureDTO(
        Double latitude,
        Double longitude,
        Double weight,
        String sourceType,
        String label
) {}
