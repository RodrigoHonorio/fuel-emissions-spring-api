package com.example.emissionsCalculator.dto.spatial;

/**
 * Represents a known emission/measurement source (e.g. fuel station or LAQN station).
 */
public record SamplePointDTO(
        Double latitude,
        Double longitude,
        Double value
) {}
