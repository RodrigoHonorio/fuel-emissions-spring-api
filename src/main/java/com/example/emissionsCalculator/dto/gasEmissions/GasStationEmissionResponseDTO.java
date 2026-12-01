package com.example.emissionsCalculator.dto.gasEmissions;

import java.time.LocalDateTime;

/**
 * <b>What it is:</b> Response record DTO for displaying emission calculations.
 * <b>What it is for:</b> Transferring the calculated emission data to the frontend or Swagger.
 */
public record GasStationEmissionResponseDTO(
        Long id,
        Long gasStationId,
        LocalDateTime calculationTimestamp,
        Double temperatureCelsius,
        Double windSpeedKmh,
        Double estimatedDailyThroughputLiters,
        Double evaporativeVocKg,
        Double spillageVocKg,
        Double totalVocKg,
        Double benzeneEmissionsG
) {}
