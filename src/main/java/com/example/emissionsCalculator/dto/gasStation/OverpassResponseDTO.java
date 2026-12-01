package com.example.emissionsCalculator.dto.gasStation;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Map;

/**
 * <b>What it is:</b> Response DTO (Data Transfer Object) of the Overpass API (OpenStreetMap).
 * <b>What it is for:</b> Carries the raw data received in JSON from the OpenStreetMap API to the Java backend without depending on persistence entities.
 * <b>Where it came from:</b> HTTP JSON response sent by the public Overpass API servers (OpenStreetMap).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record OverpassResponseDTO(
        /**
         * <b>What it is:</b> List of geographic elements.
         * <b>What it is for:</b> Stores the nodes and ways of the fuel stations.
         * <b>Where it came from:</b> 'elements' field at the root of the Overpass JSON.
         */
        List<Element> elements
) {

    /**
     * <b>What it is:</b> DTO representation of an individual geographic element (fuel point).
     * <b>What it is for:</b> Mapping the ID, coordinates (latitude/longitude) and metadata (tags) of each station.
     * <b>Where it came from:</b> Element inside the 'elements' list of the Overpass JSON.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Element(
            /** Unique ID of the node or way in OpenStreetMap. */
            Long id,
            /** Exact latitude (if it is a node). */
            Double lat,
            /** Exact longitude (if it is a node). */
            Double lon,
            /** Geographic centre of the polygon (if it is an area/way). */
            Center center,
            /** Key/value map with station metadata (e.g. name, brand, fuels). */
            Map<String, String> tags
    ) {}

    /**
     * <b>What it is:</b> Helper DTO for the geographic centroid.
     * <b>What it is for:</b> Extracts the central latitude and longitude of stations registered as areas/polygons.
     * <b>Where it came from:</b> 'center' object from the Overpass API JSON.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Center(
            /** Centroid latitude. */
            Double lat,
            /** Centroid longitude. */
            Double lon
    ) {}
}
