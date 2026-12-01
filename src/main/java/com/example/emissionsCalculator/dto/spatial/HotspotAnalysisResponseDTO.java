package com.example.emissionsCalculator.dto.spatial;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Consolidated response DTO of the hotspot analysis for reports and auditing.
 */
public record HotspotAnalysisResponseDTO(
        LocalDateTime analysisTimestamp,
        Integer totalPointsGrid,
        Integer hotspotCount,
        Double maxInterpolatedValue,
        Double hotspotThreshold,
        List<InterpolatedPointDTO> hotspots
) {}