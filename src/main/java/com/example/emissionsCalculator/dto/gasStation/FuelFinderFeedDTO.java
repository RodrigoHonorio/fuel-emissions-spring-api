package com.example.emissionsCalculator.dto.gasStation;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * <b>What it is:</b> DTO for deserialising the official Fuel Finder (GOV.UK) data feed.
 * <b>What it is for:</b> Receives updated fuel prices and station locations directly from the British government.
 * <b>Where it came from:</b> Official endpoint of the GOV.UK Fuel Finder Service API.
 */
@Data
public class FuelFinderFeedDTO {

    /**
     * <b>What it is:</b> Timestamp of the last feed update.
     * <b>What it is for:</b> Version control and auditing of the received price data.
     * <b>Where it came from:</b> 'last_updated' attribute at the root of the Fuel Finder API JSON.
     */
    @JsonProperty("last_updated")
    private String lastUpdated;

    /**
     * <b>What it is:</b> List of fuel station DTOs.
     * <b>What it is for:</b> Groups the stations and their respective prices returned in the feed.
     * <b>Where it came from:</b> 'stations' list from the Fuel Finder API JSON.
     */
    private List<StationDTO> stations;

    /**
     * <b>What it is:</b> DTO representing an individual station in the Fuel Finder feed.
     * <b>What it is for:</b> Mapping site id, brand, address, postcode and the dynamic price map.
     * <b>Where it came from:</b> Internal objects of the 'stations' list.
     */
    @Data
    public static class StationDTO {
        /** Unique ID of the establishment in the government database. */
        @JsonProperty("site_id")
        private String siteId;

        /** Commercial brand name (e.g. Shell, BP, Esso). */
        private String brand;

        /** Physical address. */
        private String address;

        /** British postcode. */
        private String postcode;

        /** DTO object with the geographic coordinates. */
        private LocationDTO location;

        /** Dynamic fuel -> price map in pence (e.g. "E10" -> 142.9). */
        private Map<String, Object> prices;
    }

    /**
     * <b>What it is:</b> Helper DTO for handling geographic coordinates.
     * <b>What it is for:</b> Converts heterogeneous latitude and longitude data into numeric Double values.
     * <b>Where it came from:</b> 'location' object returned inside each 'station' in the API JSON.
     */
    @Data
    public static class LocationDTO {
        /** Generic latitude value (may come as String or Number in the JSON). */
        private Object latitude;

        /** Generic longitude value (may come as String or Number in the JSON). */
        private Object longitude;

        /**
         * <b>What it is:</b> Utility conversion method.
         * <b>What it is for:</b> Converts the generic latitude value to Double with safe error handling.
         * <b>Where it came from:</b> DTO internal logic.
         */
        public Double getLatitudeAsDouble() {
            if (latitude == null) return null;
            try {
                return Double.parseDouble(latitude.toString());
            } catch (NumberFormatException e) {
                return null;
            }
        }

        /**
         * <b>What it is:</b> Utility conversion method.
         * <b>What it is for:</b> Converts the generic longitude value to Double with safe error handling.
         * <b>Where it came from:</b> DTO internal logic.
         */
        public Double getLongitudeAsDouble() {
            if (longitude == null) return null;
            try {
                return Double.parseDouble(longitude.toString());
            } catch (NumberFormatException e) {
                return null;
            }
        }
    }
}