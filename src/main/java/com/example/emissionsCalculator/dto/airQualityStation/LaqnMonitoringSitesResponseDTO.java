package com.example.emissionsCalculator.dto.airQualityStation;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * <b>What it is:</b> Top-level DTO for the complete response of the LAQN API.
 * <b>What it is for:</b> Input point of the JSON payload for station synchronisation.
 * <b>Where it came from:</b> Root response of the endpoint https://api.erg.ic.ac.uk/...
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LaqnMonitoringSitesResponseDTO(
        @JsonProperty("Sites")
        LaqnSitesWrapperDTO sites
) {}