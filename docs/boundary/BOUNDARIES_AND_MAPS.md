# Technical and Scientific Documentation: Ingestion of Territorial Boundaries and Urban Cartography (London Administrative Boundaries & Maps)

---

## 1. Overview for Geographic Researchers and Analysts (No Programming Required)

### 1.1. Context and Data Source
Integrated spatial analysis of fuel stations, air quality measurements and weather variables requires a **reference cartographic structure**. This module ingests and structures the official administrative boundaries of the Greater London region (*Greater London Boroughs*), obtained from the open databases of the **ONS (Office for National Statistics - Open Geography Portal)** and **Ordnance Survey (OS Boundary-Line)**.

Precise delimitation of boroughs and census zones allows point data (such as station coordinates) to be grouped into official territorial polygons for socio-economic and environmental impact analyses.

### 1.2. Spatial Scope Definition and Projection Systems
* **UK Native Spatial Reference System:** British National Grid (EPSG:27700 / OSGB36), used for accurate planar projections in metres in the United Kingdom.
* **Stored Global Projection System:** WGS 84 (EPSG:4326), the international default in decimal degrees for interoperability with the GPS ecosystem, OpenStreetMap and web APIs.
* **Cartographic Resolution:** Simplified polygonal boundaries for high vector performance without loss of regional topological precision.

### 1.3. Data Dictionary and Territorial Attributes
| Attribute / Field | Geographic / Regulatory Definition | Research Application |
| :--- | :--- | :--- |
| **GSS Code (`gss_code`)** | Unique code standardised by the British government (e.g. `E09000001` for City of London). | Statistical grouping (*Join*) with ONS census and demographic data. |
| **Borough Name (`name`)** | Official name of the administrative borough (e.g. Westminster, Camden, Greenwich). | Territorial categorisation and report generation by local authority. |
| **Area ($km^2$) (`area_sqkm`)** | Surface area of the polygon calculated in square kilometres. | Calculation of station density per $km^2$ and emission flow per area. |
| **Geometry (`geometry`)** | Vector geometric object of type `MultiPolygon` stored in geodetic format. | Execution of spatial queries (*Point-in-Polygon*, *Buffer*, *Intersection*). |

---

## 2. Technical Overview for Software Engineers and Developers

### 2.1. Solution Architecture and Spatial Data Flow
Ingestion consumes cartographic data via a **GeoJSON REST Service**, converting geographic features into spatial JPA entities persisted via **PostGIS** (the PostgreSQL spatial extension).

```
[ ONS / Ordnance Survey GeoJSON API ]
         │ (HTTP GET - GeoJSON FeatureCollection)
         ▼
[ GeoJsonFeatureCollectionDto ] ─── (Jackson / GeoJSON parsing)
         │
         ▼
[ BoundaryIngestionService ] ────── (Topological Transformation & JTS Geometry)
         │
         ▼
[ LondonBorough (JPA + PostGIS) ] ── (MultiPolygon Geometry Persistence EPSG:4326)
         │
         ▼
[ PostgreSQL + PostGIS (Table: london_boroughs) ]
```

### 2.2. Spatial Geometry Support in Spring Boot
The module uses the **JTS (Java Topology Suite)** library integrated with **Hibernate Spatial**:
* **Geometric Type:** `org.locationtech.jts.geom.MultiPolygon`.
* **SQL Mapping:** Native `geometry(MultiPolygon, 4326)` type in PostgreSQL.
* **Spatial Indexing:** Automatic creation of **GIST** (*Generalized Search Tree*) indexes on the `geometry` column to speed up topological operations `$O(\log N)$`.

---

## 3. Code Structure and Module Components

### 3.1. Cartographic Ingestion DTOs

#### `GeoJsonFeatureDto.java`

```java
package com.example.emissionsCalculator.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

/**
 * DTO for mapping an individual GeoJSON Feature containing properties and geometry.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoJsonFeatureDto(
        @JsonProperty("type") String type,
        @JsonProperty("properties") Map<String, Object> properties,
        @JsonProperty("geometry") Map<String, Object> geometry
) {
}
```

#### `GeoJsonFeatureCollectionDto.java`

```java
package com.example.emissionsCalculator.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Root DTO for the GeoJSON API response (collection of territorial boundaries).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GeoJsonFeatureCollectionDto(
        @JsonProperty("type") String type,
        @JsonProperty("features") List<GeoJsonFeatureDto> features
) {
}
```

---

### 3.2. Spatial JPA Entity

#### `LondonBorough.java`

```java
package com.example.emissionsCalculator.entity;

import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.MultiPolygon;

import java.time.LocalDateTime;

/**
 * JPA entity for mapping the territorial boundaries of the London Boroughs in PostGIS.
 */
@Entity
@Table(name = "london_boroughs", indexes = {
        @Index(name = "idx_borough_gss_code", columnList = "gss_code", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LondonBorough {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gss_code", nullable = false, unique = true, length = 20)
    private String gssCode;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "area_sqkm")
    private Double areaSqKm;

    @Column(name = "geometry", columnDefinition = "geometry(MultiPolygon,4326)")
    private MultiPolygon geometry;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
```

---

### 3.3. Spatial Repository Layer

#### `LondonBoroughRepository.java`

```java
package com.example.emissionsCalculator.repository;

import com.example.emissionsCalculator.entity.LondonBorough;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LondonBoroughRepository extends JpaRepository<LondonBorough, Long> {

    Optional<LondonBorough> findByGssCode(String gssCode);

    /**
     * PostGIS query: Identifies which Borough contains a point (Longitude/Latitude).
     */
    @Query(value = """
            SELECT * FROM london_boroughs b
            WHERE ST_Contains(b.geometry, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326))
            LIMIT 1
            """, nativeQuery = true)
    Optional<LondonBorough> findBoroughContainingPoint(@Param("latitude") Double latitude,
                                                       @Param("longitude") Double longitude);
}
```

---

### 3.4. Service Layer

#### `BoundaryIngestionService.java`

```java
package com.example.emissionsCalculator.service;

import com.example.emissionsCalculator.dto.GeoJsonFeatureCollectionDto;
import com.example.emissionsCalculator.dto.GeoJsonFeatureDto;
import com.example.emissionsCalculator.entity.LondonBorough;
import com.example.emissionsCalculator.repository.LondonBoroughRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BoundaryIngestionService {

    private final LondonBoroughRepository repository;
    private final ObjectMapper objectMapper;
    private final RestClient restClient = RestClient.create();
    private final GeometryFactory geometryFactory = new GeometryFactory();

    private static final String BOUNDARIES_API_URL =
            "https://services1.arcgis.com/ESMARspOiHYMwA3A/arcgis/rest/services/Local_Authority_Districts_December_2021_GB_BFC/FeatureServer/0/query?where=LAD21NM%20LIKE%20'%25'&outFields=LAD21CD,LAD21NM&outSR=4326&f=geojson";

    @Transactional
    public int syncLondonBoroughs() {
        log.info("⏳ Connecting to the GeoJSON API to synchronise the London Borough boundaries...");

        try {
            GeoJsonFeatureCollectionDto response = restClient.get()
                    .uri(BOUNDARIES_API_URL)
                    .retrieve()
                    .body(GeoJsonFeatureCollectionDto.class);

            if (response == null || response.features() == null) {
                log.warn("⚠️ No geographic feature returned by the Boundaries API.");
                return 0;
            }

            GeoJsonReader reader = new GeoJsonReader(geometryFactory);
            List<LondonBorough> boroughsToSave = new ArrayList<>();

            for (GeoJsonFeatureDto feature : response.features()) {
                String gssCode = (String) feature.properties().get("LAD21CD");
                String name = (String) feature.properties().get("LAD21NM");

                if (gssCode != null && name != null) {
                    String jsonGeometry = objectMapper.writeValueAsString(feature.geometry());
                    Geometry parsedGeometry = reader.read(jsonGeometry);
                    parsedGeometry.setSRID(4326);

                    MultiPolygon multiPolygon = convertToMultiPolygon(parsedGeometry);

                    LondonBorough borough = repository.findByGssCode(gssCode)
                            .orElse(LondonBorough.builder().gssCode(gssCode).build());

                    borough.setName(name);
                    borough.setGeometry(multiPolygon);
                    borough.setAreaSqKm(parsedGeometry.getArea() * 111.0 * 111.0); // Area approximation in km²
                    borough.setUpdatedAt(LocalDateTime.now());

                    boroughsToSave.add(borough);
                }
            }

            repository.saveAll(boroughsToSave);
            log.info("✅ Territorial boundaries synchronised successfully! {} boroughs saved.", boroughsToSave.size());
            return boroughsToSave.size();

        } catch (Exception e) {
            log.error("❌ Error while synchronising cartographic boundaries: {}", e.getMessage(), e);
            throw new RuntimeException("Failure ingesting cartographic boundaries: " + e.getMessage(), e);
        }
    }

    private MultiPolygon convertToMultiPolygon(Geometry geom) {
        if (geom instanceof MultiPolygon mp) {
            return mp;
        } else if (geom instanceof org.locationtech.jts.geom.Polygon p) {
            return geometryFactory.createMultiPolygon(new org.locationtech.jts.geom.Polygon[]{p});
        }
        throw new IllegalArgumentException("Unsupported geometric type: " + geom.getGeometryType());
    }
}
```

---

### 3.5. REST Control Layer

#### `BoundaryIngestionController.java`

```java
package com.example.emissionsCalculator.controller;

import com.example.emissionsCalculator.service.BoundaryIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/boundaries/london-boroughs")
@RequiredArgsConstructor
public class BoundaryIngestionController {

    private final BoundaryIngestionService service;

    @PostMapping("/sync")
    public ResponseEntity<String> syncBoroughs() {
        try {
            int total = service.syncLondonBoroughs();
            return ResponseEntity.ok("Synchronisation of cartographic boundaries completed! " + total + " boroughs processed.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error in cartographic synchronisation: " + e.getMessage());
        }
    }
}
```

---

## 4. Execution, Validation and PostGIS Spatial Query Instructions

### 4.1. How to Run the Ingestion
* **Via Swagger UI:** Open `http://localhost:8081/swagger-ui/index.html` → `boundary-ingestion-controller` → `POST /api/boundaries/london-boroughs/sync` → **Execute**.
* **Via cURL:**
  ```bash
  curl -X POST "http://localhost:8081/api/boundaries/london-boroughs/sync"
  ```

### 4.2. Advanced PostGIS Validation Queries Across Modules

#### 1. Associating Fuel Stations with Their Respective Boroughs (*Point-in-Polygon Join*)
```sql
SELECT 
    b.name AS borough_name,
    COUNT(g.id) AS total_gas_stations
FROM london_boroughs b
LEFT JOIN gas_stations g 
    ON ST_Contains(b.geometry, ST_SetSRID(ST_MakePoint(g.longitude, g.latitude), 4326))
GROUP BY b.name
ORDER BY total_gas_stations DESC;
```

#### 2. Associating Air Quality Stations (LAQN) with the Boroughs
```sql
SELECT 
    b.name AS borough_name,
    a.site_code,
    a.site_name,
    a.site_type
FROM air_quality_stations a
JOIN london_boroughs b 
    ON ST_Contains(b.geometry, ST_SetSRID(ST_MakePoint(a.longitude, a.latitude), 4326))
ORDER BY b.name;
```

#### 3. Exporting the Territorial Boundary in GeoJSON Format for Visualisation in QGIS / Leaflet
```sql
SELECT 
    name, 
    gss_code, 
    ST_AsGeoJSON(geometry) AS geojson_geometry
FROM london_boroughs;
```
