# Technical and Scientific Documentation: Ingestion of Geographic-Operational Data via OpenStreetMap (Overpass API)

---

## 1. Overview for Researchers and Analysts (No Programming Required)

### 1.1. Context and Data Source
The georeferenced fuel station data uses **OpenStreetMap (OSM)** as its primary source, the global collaborative open geographic data ecosystem maintained by the OpenStreetMap Foundation.

In urban data science, spatial analysis and quantitative geography, OSM is widely recognised for the richness of its Point of Interest (POI) metadata.

### 1.2. Spatial Scope and Taxonomy
* **Geodetic Reference System:** WGS 84 (EPSG:4326), the international default for global latitude and longitude coordinates in decimal degrees.
* **Taxonomic Filter (Key-Value):** `amenity = fuel`. In the OSM ontology, this key classifies public or private facilities for refuelling motor vehicles.
* **Territorial Boundary:** London metropolitan region (*Greater London* / administrative division code GB-ENG).

### 1.3. Collected Attributes and Analytical Importance
| Attribute / Field | Scientific / Domain Description | Research Application |
| :--- | :--- | :--- |
| **Node ID (`osm_id`)** | Globally unique identifier of the node in the OpenStreetMap graph. | Guarantees traceability, auditability and spatial joins. |
| **Latitude & Longitude** | Precise geographic coordinates of the station's central point. | Spatial density, accessibility and coverage buffer analyses. |
| **Name / Brand** | Legal name or trading brand (e.g. Shell, BP, Esso). | Analysis of spatial competition and market share. |
| **Street / Postcode** | Full postal address and British addressing code (UK Postcode). | Grouping by census sectors and socio-economic areas. |
| **AdBlue / Services** | Presence of AdBlue (Arla 32) pumps or cans, tyre inflators, etc. | Studies of heavy goods transport logistics and green infrastructure. |

---

## 2. Technical Overview for Software Engineers and Developers

### 2.1. Ingestion Solution Architecture
Ingestion performs a synchronous HTTP REST request to the **Overpass API** (OSM raw data query service via the Overpass QL language).

```
[ Overpass API Server ]
         │ (HTTP POST/GET with Overpass QL)
         ▼
[ OverpassResponseDto ] ──── (Jackson / JSON mapping)
         │
         ▼
[ OsmGasStationIngestionService ] ──── (DTO to Entity conversion)
         │
         ▼
[ GasStation (JPA Entity) ] ──── (Persistence via Spring Data JPA)
         │
         ▼
[ PostgreSQL Database ]
```

### 2.2. Query Language: Overpass QL
The search uses the following Overpass QL structure encoded in the request:

```query
[out:json][timeout:25];
area["ISO3166-2"="GB-ENG"]["name"="Greater London"]->.searchArea;
(
  node["amenity"="fuel"](area.searchArea);
  way["amenity"="fuel"](area.searchArea);
);
out body;
>;
out skel qt;
```

### 2.3. Class and Component Mapping in the Project
1. **DTO (`OverpassResponseDto.java`):** Captures the hierarchical JSON structure returned by the Overpass API (`elements[]`, `tags`, `lat`, `lon`).
2. **Entity (`GasStation.java`):** Maps the `gas_stations` table in PostgreSQL using JPA annotations (`@Entity`, `@Table`, `@Id`).
3. **Service (`OsmGasStationIngestionService.java`):**
   * Makes the call via `RestTemplate` or `WebClient`.
   * Iterates over the `elements` list.
   * Sanitises strings (*parsing*) and prevents duplicates (`upsert` or check by `osm_id`).
4. **Controller (`OsmGasStationIngestionController.java`):**
   * Exposes the HTTP endpoint `POST /api/gas-stations/sync`.
   * Triggers synchronisation on demand.

---

## 3. Execution and Test Instructions

### How to Run the Endpoint
* **Via Swagger UI:** Open `http://localhost:8081/swagger-ui/index.html` → `osm-gas-station-ingestion-controller` → `POST /api/gas-stations/sync` → **Execute**.
* **Via cURL:**
  ```bash
  curl -X POST "http://localhost:8081/api/gas-stations/sync"
  ```
