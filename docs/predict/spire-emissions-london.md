# 🌍 S.P.I.R.E. Emissions Engine & Predictive Platform (London)

Advanced platform for analytical engineering, geospatial monitoring and predictive simulation of evaporative emissions and air pollutants for Greater London.

---

## 🏛️ 1. System Architecture Overview
The ecosystem is built on a modular architecture in **Spring Boot**, integrating government and open-source data sources in real time with advanced scientific calculation engines.

* **MVEL Scientific Engine (`DynamicScientificEmissionModelStrategy`)**: Evaluates physico-chemical and regulatory rules imported from scientific files (CSV/PDF) with strict security against hostile code injection.
* **Dynamic Traffic Estimator (`StationThroughputEstimator`)**: Calculates daily volume and fuel split (E10, Ethanol, Diesel) per station based on real CMA criteria (supermarkets, motorways, major brands and density by *postcode*).
* **Geospatial Monitoring and Hotspots (`SpatialHotspotService`)**: Cross-references station data and LAQN stations using IDW spatial interpolation (Inverse Distance Weighting) and Gaussian plume models (Pasquill-Gifford) for automatic detection of severity alerts (`CRITICAL`, `WARNING`, `DANGER`).

---

## 🔮 2. "What-If Scenarios" Predictive Simulation Module
The new advanced endpoint lets analysts and policymakers simulate the future impact of extreme weather and traffic scenarios.

### HTTP Endpoint
* **URL:** `POST /api/predict/what-if`
* **Content-Type:** `application/json`

### Example Payload (Request)
```json
{
  "borough": "Westminster",
  "throughputMultiplier": 1.30,
  "temperatureCelsius": 35.0,
  "windSpeedKmh": 6.5,
  "relativeHumidity": 40.0,
  "simulationTimestamp": "2026-10-15T16:00:00"
}
```
