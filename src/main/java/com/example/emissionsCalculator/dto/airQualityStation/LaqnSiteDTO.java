package com.example.emissionsCalculator.dto.airQualityStation;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * <b>What it is:</b> DTO for deserialisation of the metadata of a London Air Quality Network (LAQN) station.
 * <b>What it is for:</b> Mapping 100% of the attributes of the 'Site' node returned by Imperial College London (Data First).
 * <b>Where it came from:</b> Elemento 'Site' dentro of the response JSON of the LAQN API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LaqnSiteDTO(
        @JsonProperty("@SiteCode")
        String siteCode,

        @JsonProperty("@SiteName")
        String siteName,

        @JsonProperty("@SiteType")
        String siteType,

        @JsonProperty("@Latitude")
        Double latitude,

        @JsonProperty("@Longitude")
        Double longitude,

        @JsonProperty("@LatitudeWGS84")
        Double latitudeWGS84,

        @JsonProperty("@LongitudeWGS84")
        Double longitudeWGS84,

        @JsonProperty("@InService")
        String inService,

        @JsonProperty("@LocalAuthorityCode")
        String localAuthorityCode,

        @JsonProperty("@LocalAuthorityName")
        String localAuthorityName,

        @JsonProperty("@DataOwner")
        String dataOwner,

        @JsonProperty("@DataManager")
        String dataManager
) {}