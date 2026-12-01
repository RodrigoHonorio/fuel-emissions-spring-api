package com.example.emissionsCalculator.dto.spatial;

/**
 * Represents a sampled point in the IDW spatial interpolation grid.
 */
public record InterpolatedPointDTO(
        Double latitude,
        Double longitude,
        Double interpolatedValue,
        Boolean isHotspot
) {}
