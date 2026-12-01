package com.example.emissionsCalculator.enums.boundary;

import lombok.Getter;

/**
 * <b>What it is:</b> Configuration enum for the ONS (ArcGIS) endpoints and parameters.
 * <b>What it is for:</b> Centralising external URLs and geographic filters, avoiding "magic strings" and easing maintenance if the source changes.
 */
@Getter
public enum LondonBoundaryApi {

    ONS_ARCGIS_DISTRICTS(
            "https://services1.arcgis.com/ESMARspQHYMw9BZ9/arcgis/rest/services/Local_Authority_Districts_December_2022_UK_BFC_V2/FeatureServer/0/query",
            "LAD22CD LIKE 'E09%'", // Specific filter for the 33 London boroughs
            "4326",                 // Sistema of reference espacial WGS84 (latitude/longitude default)
            "geojson"               // Format of response esperado
    );

    private final String baseUrl;
    private final String whereClause;
    private final String outSr;
    private final String format;

    LondonBoundaryApi(String baseUrl, String whereClause, String outSr, String format) {
        this.baseUrl = baseUrl;
        this.whereClause = whereClause;
        this.outSr = outSr;
        this.format = format;
    }
}
