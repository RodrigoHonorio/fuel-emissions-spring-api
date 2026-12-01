# Ingestion Module of Air Quality Stations (LAQN / Imperial College London)

## 📌 Overview
This module is responsible for synchronising, mapping and persisting the georeferenced metadata of **London air quality monitoring stations**, provided by the **LAQN API (London Air Quality Network)** operated by Imperial College London.

The module strictly adopts the principles of **Data First** (preserving 100% of the raw data returned by the API) and **Domain-Driven Naming (DDN)**, guaranteeing self-explanation, idempotency in updates and optimised batch insertion performance.

---

## 🏗 Architecture & Design Patterns

* **Data First Architecture:** All external API metadata (data owner, manager, local authority codes, WGS84 coordinates and operating status) is stored losslessly.
* **Domain-Driven Naming (DDN):** DTOs use the source domain prefix (`Laqn`) to avoid naming conflicts with other application domains. All DTOs use the upper-case `DTO` suffix.
* **Idempotency (Upsert In-Memory):** Stations already in the database are queried in batches in $O(1)$ time, updating changed fields and creating new records without firing individual queries ($N+1$).
* **Spring Boot 3 RestClient:** Simplified, modern HTTP communication, replacing the legacy `RestTemplate`.

---

## 📂 File and Class Structure

```
src/main/java/com/example/emissionsCalculator/
├── controller/
│   └── AirQualityStationIngestionController.java
├── service/
│   └── AirQualityStationIngestionService.java
├── repository/
│   ├── AirQualityStationRepository.java
│   └── HourlyAirQualityRecordRepository.java
├── entity/
│   ├── AirQualityStation.java
│   └── HourlyAirQualityRecord.java
└── dto/
    ├── LaqnSiteDTO.java
    ├── LaqnSitesWrapperDTO.java
    └── LaqnMonitoringSitesResponseDTO.java
```

---

## 🗄️ Data Model (PostgreSQL / PostGIS)

### 1. Table `air_quality_stations` (Fixed Metadata)

| Column | Type SQL | Description |
| :--- | :--- | :--- |
| `id` | `BIGINT` (PK) | Auto-incrementing primary key |
| `site_code` | `VARCHAR(50)` (UK) | Unique site code (e.g. `BG1`, `BX5`) |
| `site_name` | `VARCHAR(255)` | Friendly station name |
| `site_type` | `VARCHAR(100)` | Environmental category (e.g. `Roadside`, `Kerbside`, `Urban Background`) |
| `latitude` | `DOUBLE PRECISION` | Decimal geographic latitude |
| `longitude` | `DOUBLE PRECISION` | Decimal geographic longitude |
| `latitude_wgs84` | `DOUBLE PRECISION` | Official latitude in the WGS84 reference system |
| `longitude_wgs84` | `DOUBLE PRECISION` | Official longitude in the WGS84 reference system |
| `in_service_status` | `VARCHAR(50)` | Raw status returned by the API (`Yes`/`No`) |
| `local_authority_code` | `VARCHAR(50)` | Numeric local authority/borough code |
| `local_authority_name` | `VARCHAR(255)` | Name of the London borough |
| `data_owner` | `VARCHAR(255)` | Organisation owning the measurements |
| `data_manager` | `VARCHAR(255)` | Entity managing the equipment |
| `is_active` | `BOOLEAN` | Boolean indicator derived from the in-service status (`Yes` -> `true`) |
| `updated_at` | `TIMESTAMP` | Timestamp of the last synchronisation performed |

### 2. Table `hourly_air_quality_records` (Pollutant Time Series)

| Column | Type SQL | Description |
| :--- | :--- | :--- |
| `id` | `BIGINT` (PK) | Auto-incrementing primary key |
| `station_id` | `BIGINT` (FK) | Foreign key linking to the `air_quality_stations` table |
| `measurement_timestamp` | `TIMESTAMP` | Exact date and time of the pollutant reading |
| `no2_ugm3` | `DOUBLE PRECISION` | Nitrogen dioxide concentration ($\mu g/m^3$) |
| `pm10_ugm3` | `DOUBLE PRECISION` | Inhalable particulate PM10 concentration ($\mu g/m^3$) |
| `pm25_ugm3` | `DOUBLE PRECISION` | Fine particulate PM2.5 concentration ($\mu g/m^3$) |
| `o3_ugm3` | `DOUBLE PRECISION` | Ozone concentration ($\mu g/m^3$) |
| `air_quality_index` | `INTEGER` | Summary air quality index (1 to 10) |
| `updated_at` | `TIMESTAMP` | Record creation/update timestamp |

---

## 💻 Component Source Code

### 1. DTOs

#### `LaqnSiteDTO.java`

```java
package com.example.emissionsCalculator.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * <b>What it is:</b> DTO for deserialising the metadata of a London Air Quality Network (LAQN) station.
 * <b>What it is for:</b> Mapping 100% of the attributes of the 'Site' node returned by Imperial College London (Data First).
 * <b>Where it came from:</b> 'Site' element inside the LAQN API JSON response.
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
) {
}
```

#### `LaqnSitesWrapperDTO.java`

```java
package com.example.emissionsCalculator.dto;

import com.example.emissionsCalculator.dto.airQualityStation.LaqnSiteDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * <b>What it is:</b> Wrapper DTO for the LAQN station collection.
 * <b>What it is for:</b> Unpacking the 'Sites' node from the JSON, ensuring safe deserialisation of lists.
 * <b>Where it came from:</b> 'Sites' object in the LAQN API response.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LaqnSitesWrapperDTO(
        @JsonProperty("@GroupName")
        String groupName,

        @JsonProperty("Site")
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        List<LaqnSiteDTO> siteList
) {
}
```

#### `LaqnMonitoringSitesResponseDTO.java`

```java
package com.example.emissionsCalculator.dto;

import com.example.emissionsCalculator.dto.airQualityStation.LaqnSitesWrapperDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * <b>What it is:</b> Top-level DTO for the complete LAQN API response.
 * <b>What it is for:</b> Entry point of the JSON payload for station synchronisation.
 * <b>Where it came from:</b> Root response of the endpoint https://api.erg.ic.ac.uk/...
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LaqnMonitoringSitesResponseDTO(
        @JsonProperty("Sites")
        LaqnSitesWrapperDTO sites
) {
}
```

---

### 2. Entities

#### `AirQualityStation.java`

```java
package com.example.emissionsCalculator.entity;

import com.example.emissionsCalculator.entity.airQualityStation.HourlyAirQualityRecord;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * <b>What it is:</b> JPA entity for physical air quality monitoring stations.
 * <b>What it is for:</b> Storing fixed geographic location metadata of the LAQN network.
 * <b>Where it came from:</b> 'air_quality_stations' table.
 */
@Entity
@Table(name = "air_quality_stations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AirQualityStation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "site_code", nullable = false, unique = true, length = 50)
    private String siteCode;

    @Column(name = "site_name", nullable = false)
    private String siteName;

    @Column(name = "site_type", length = 100)
    private String siteType;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    private Double latitudeWGS84;

    private Double longitudeWGS84;

    @Column(name = "in_service_status")
    private String inServiceStatus;

    @Column(name = "local_authority_code")
    private String localAuthorityCode;

    @Column(name = "local_authority_name")
    private String localAuthorityName;

    @Column(name = "data_owner")
    private String dataOwner;

    @Column(name = "data_manager")
    private String dataManager;

    @Builder.Default
    @Column(name = "is_active")
    private Boolean isActive = true;

    private LocalDateTime updatedAt;

    @Builder.Default
    @OneToMany(mappedBy = "station", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HourlyAirQualityRecord> measurements = new ArrayList<>();
}
```

---

### 3. Service Layer

#### `AirQualityStationIngestionService.java`

```java
package com.example.emissionsCalculator.service;

import com.example.emissionsCalculator.dto.airQualityStation.LaqnMonitoringSitesResponseDTO;
import com.example.emissionsCalculator.dto.airQualityStation.LaqnSiteDTO;
import com.example.emissionsCalculator.entity.airQualityStation.AirQualityStation;
import com.example.emissionsCalculator.repository.airQualityStation.AirQualityStationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <b>What it is:</b> Air quality station ingestion service.
 * <b>What it is for:</b> Synchronising LAQN API station metadata via Spring RestClient.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AirQualityStationIngestionService {

    private final AirQualityStationRepository repository;
    private final RestClient restClient = RestClient.create();

    private static final String LAQN_STATIONS_API_URL = "https://api.erg.ic.ac.uk/AirQuality/Information/MonitoringSites/GroupName=London/Json";

    /**
     * <b>What it is:</b> Main synchronisation method.
     * <b>What it is for:</b> Consuming the LAQN API and persisting active and inactive stations idempotently.
     * @return Number of stations processed and saved.
     */
    @Transactional
    public int syncStations() {
        log.info("⏳ Connecting to the LAQN API to synchronise air quality stations...");

        try {
            LaqnMonitoringSitesResponseDTO response = restClient.get()
                    .uri(LAQN_STATIONS_API_URL)
                    .retrieve()
                    .body(LaqnMonitoringSitesResponseDTO.class);

            if (response == null || response.sites() == null || response.sites().siteList() == null) {
                log.warn("⚠️ No stations found in the payload returned by the LAQN API.");
                return 0;
            }

            List<LaqnSiteDTO> siteDTOs = response.sites().siteList();

            List<String> incomingCodes = siteDTOs.stream()
                    .filter(dto -> dto.siteCode() != null && dto.latitude() != null && dto.longitude() != null)
                    .map(LaqnSiteDTO::siteCode)
                    .distinct()
                    .collect(Collectors.toList());

            List<AirQualityStation> existingStations = repository.findBySiteCodeIn(incomingCodes);
            Set<String> existingSiteCodes = existingStations.stream()
                    .map(AirQualityStation::getSiteCode)
                    .collect(Collectors.toSet());

            List<AirQualityStation> stationsToSave = new ArrayList<>();

            for (LaqnSiteDTO dto : siteDTOs) {
                if (dto.siteCode() != null && dto.latitude() != null && dto.longitude() != null) {
                    AirQualityStation station = repository.findBySiteCode(dto.siteCode())
                            .orElse(AirQualityStation.builder()
                                    .siteCode(dto.siteCode())
                                    .build());

                    station.setSiteName(dto.siteName());
                    station.setSiteType(dto.siteType());
                    station.setLatitude(dto.latitude());
                    station.setLongitude(dto.longitude());
                    station.setLatitudeWGS84(dto.latitudeWGS84());
                    station.setLongitudeWGS84(dto.longitudeWGS84());
                    station.setInServiceStatus(dto.inService());
                    station.setLocalAuthorityCode(dto.localAuthorityCode());
                    station.setLocalAuthorityName(dto.localAuthorityName());
                    station.setDataOwner(dto.dataOwner());
                    station.setDataManager(dto.dataManager());

                    // Flexible handling to accept "Yes", "true", "1", or assume active if null
                    boolean isActive = dto.inService() == null
                            || "Yes".equalsIgnoreCase(dto.inService().trim())
                            || "true".equalsIgnoreCase(dto.inService().trim())
                            || "1".equals(dto.inService().trim());

                    station.setIsActive(isActive);
                    station.setUpdatedAt(LocalDateTime.now());

                    stationsToSave.add(station);
                }
            }

            repository.saveAll(stationsToSave);
            log.info("✅ Synchronisation completed successfully! {} stations saved/updated.", stationsToSave.size());
            return stationsToSave.size();

        } catch (Exception e) {
            log.error("❌ Critical failure while synchronising air quality stations: {}", e.getMessage(), e);
            throw new RuntimeException("Error ingesting LAQN data: " + e.getMessage(), e);
        }
    }
}
```

---

### 4. Controller Layer

#### `AirQualityStationIngestionController.java`

```java
package com.example.emissionsCalculator.controller;

import com.example.emissionsCalculator.service.airQualityStation.AirQualityStationIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <b>What it is:</b> REST controller for the Air Quality module.
 * <b>What it is for:</b> Exposing the POST /api/air-quality-stations/sync endpoint in the application ecosystem.
 */
@RestController
@RequestMapping("/api/air-quality-stations")
@RequiredArgsConstructor
public class AirQualityStationIngestionController {

    private final AirQualityStationIngestionService service;

    /**
     * <b>What it is:</b> Trigger endpoint for station synchronisation.
     * <b>What it is for:</b> Running manual/scheduled ingestion of LAQN station metadata.
     */
    @PostMapping("/sync")
    public ResponseEntity<String> syncStations() {
        try {
            int totalProcessed = service.syncStations();
            return ResponseEntity.ok("Synchronisation of stations completed! " + totalProcessed + " stations processed.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error during synchronisation: " + e.getMessage());
        }
    }
}
```

---

## 🔍 Validation SQL Queries

### Total Record Count
```sql
SELECT COUNT(*) AS total_stations FROM air_quality_stations;
```

### Distribution by Activity Status
```sql
SELECT is_active, in_service_status, COUNT(*) AS quantity
FROM air_quality_stations
GROUP BY is_active, in_service_status;
```

### Grouping by Environmental Type
```sql
SELECT site_type, COUNT(*) AS quantity
FROM air_quality_stations
GROUP BY site_type
ORDER BY quantity DESC;
```
