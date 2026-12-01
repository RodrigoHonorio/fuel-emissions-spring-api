package com.example.emissionsCalculator.dto.airQualityStation;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * <b>What it is:</b> Wrapper DTO for the LAQN station collection.
 * <b>What it is for:</b> Unpacking the 'Sites' node from the JSON, ensuring safe deserialisation of lists.
 * <b>Where it came from:</b> Objeto 'Sites' in the response of the LAQN API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LaqnSitesWrapperDTO(
        @JsonProperty("@GroupName")
        String groupName,

        @JsonProperty("Site")
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        List<LaqnSiteDTO> siteList
) {}