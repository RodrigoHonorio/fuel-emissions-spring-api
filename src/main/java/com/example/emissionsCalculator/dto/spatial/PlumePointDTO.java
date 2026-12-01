package com.example.emissionsCalculator.dto.spatial;

/**
 * Represents a sampled point in the plume pollution dispersion grid.
 */
public record PlumePointDTO(
        Double latitude,
        Double longitude,
        Double concentration,
        Double downwindDistanceMeters,
        Double crosswindDistanceMeters
) {}
