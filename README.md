# S.P.I.R.E. — Fuel Emissions Spring API

Enterprise-grade Spring Boot REST API for calculating fuel and VOC emissions, featuring clean MVC architecture, DTO records, global exception handling, PostgreSQL/PostGIS integration, and automated web layer tests.

**S.P.I.R.E. (System for Pollution & Integrated Refueling Emissions)** models, in real time, the dispersion of volatile organic compound (VOC) emissions from fuel stations across Greater London, combining official open data with scientific emission models.

## What it does

- **Evaporative emissions (EPA AP-42 + Antoine):** estimates VOC and benzene emissions from fuel storage and refuelling, using temperature, wind and station throughput.
- **CETESB 2015 refuelling model:** re-estimates refuelling (vapour displacement) losses and audits them against the EPA AP-42 baseline.
- **Dynamic scientific rules (MVEL):** scientific articles in PDF with parameterised formulas in CSV are executed by a sandboxed MVEL engine, without recompiling the code.
- **Temporal simulation:** bidirectional simulation batches (lookback into the past + forecast into the future) run asynchronously in the background.
- **Spatial analysis:** Gaussian plume dispersion, IDW interpolation and hotspot detection over London boroughs, rendered on a Leaflet map.
- **Data ingestion:** CMA fuel prices (GOV.UK Fuel Finder), OpenStreetMap/Overpass, LAQN air quality stations (Imperial College London), Open-Meteo weather forecasts and ONS administrative boundaries.

## Tech stack

- Java 21, Spring Boot 3.2 (Web, Data JPA, Security, Scheduling, Async)
- PostgreSQL + PostGIS, Hibernate Spatial, Flyway (disabled by default)
- MVEL expression engine, Lombok, JJWT authentication
- Leaflet map frontend served from `src/main/resources/static`

## Running locally

Requirements: JDK 21, Maven, PostgreSQL with the PostGIS extension and a database named `emissions_db` (see `src/main/resources/application.properties`).

```bash
./mvnw spring-boot:run
```

The API runs on port `8080`.

## Main endpoints

| Endpoint | Description |
| --- | --- |
| `POST /api/emissions/calculate` | Calculate emissions for the current hour |
| `GET /api/emissions` | Paginated emissions |
| `GET /api/emissions/map-latest` | Latest emissions per station (map) |
| `POST /api/cma-gas-stations/sync` | Ingest CMA fuel price data |
| `POST /api/gas-stations/sync` | Ingest OpenStreetMap fuel stations |
| `POST /api/air-quality-stations/sync` | Ingest LAQN air quality stations |
| `POST /api/weather-forecast/sync` | Ingest Open-Meteo weather forecast |
| `POST /api/london-boundaries/sync` | Ingest ONS London boundaries |
| `POST /api/scientific-rules/upload` | Upload scientific rules (CSV + PDF) |
| `POST /api/simulations/run` | Run a temporal simulation batch |
| `POST /api/predict/what-if` | What-if scenario prediction |
| `GET /api/spatial/heatmap-data` | Heatmap data |
| `GET /api/hotspots` | Emission hotspots |
| `POST /api/system/sync-all` | Run the full data pipeline |
| `POST /api/auth/register` · `POST /api/auth/login` | Authentication (JWT) |

## Project structure

```
src/main/java/com/example/emissionsCalculator/
├── controller/     # REST controllers
├── service/        # Orchestration and ingestion services
├── engine/         # Scientific engines (spatial, MVEL, emissions)
├── entity/         # JPA entities
├── repository/     # Spring Data repositories
├── dto/            # DTO records
├── enums/          # Constants and configuration enums
└── security/       # JWT authentication and security config
src/main/resources/
├── application.properties
├── schema.sql
└── static/         # Leaflet map frontend (HTML/JS/CSS)
docs/               # Technical documentation per module
```

## Documentation

Detailed technical documentation lives in `docs/`:

- `docs/gasEmissions/GAS_STATION_EMISSIONS.md` — EPA AP-42 / Antoine emission model
- `docs/spatial/SPIRE_EMISSIONS_FRAMEWORK_V2.md` — S.P.I.R.E. framework and CETESB model
- `docs/ESMF/SCIENTIFIC_MODELS_FRAMEWORK.md` — Extensible scientific models framework
- `docs/scientific/DYNAMIC_SIMULATION_AND_SECURITY_FRAMEWORK.md` — Temporal simulation and MVEL security
- `docs/gasStation/` — CMA and OpenStreetMap ingestion
- `docs/airQualityStation/` — LAQN air quality module
- `docs/weather/` — Open-Meteo weather ingestion
- `docs/boundary/` — London boundaries and maps
- `docs/predict/` — S.P.I.R.E. emissions engine and predictions

## Tests

```bash
./mvnw test
```
