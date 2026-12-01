# Technical and Scientific Documentation: Ingestion of Weather Data and Climate Time Series (Open-Meteo API)

---

## 1. Overview for Environmental Researchers and Analysts (No Programming Required)

### 1.1. Context and Data Source
Modelling atmospheric emissions of **Volatile Organic Compounds (VOCs)** at refuelling stations requires high temporal resolution microclimate data. Forecast and historical weather data are obtained via the **Open-Meteo API**, which integrates highly accurate global numerical weather forecast models, such as:
* **ECMWF (European Centre for Medium-Range Weather Forecasts):** High spatial resolution IFS model.
* **GFS / NOAA (National Oceanic and Atmospheric Administration - USA):** Global numerical forecast model with high variability.
* **ERA5 Reanalysis:** Climate reanalysis from the Copernicus Climate Change Service for retrospective historical data.

### 1.2. Scientific Relevance to Fugitive Emissions Chemistry
In environmental engineering and the physical chemistry of hydrocarbons, air temperature and microclimate play a direct role in fuel evaporation:
* **Reid Vapour Pressure (RVP):** The volatility of aromatic compounds (such as benzene, toluene, xylene) increases exponentially with rising ambient temperature ($T$).
* **Losses During Refuelling (*Refueling Losses*):** Rising temperature expands the vapour phase inside underground tanks and vehicle tanks, forcing gases out into the atmosphere during pumping.
* **Secondary Factors (Wind and Humidity):** Wind speed ($km/h$) influences pollutant dispersion in the urban boundary layer, while humidity and precipitation affect the atmospheric residence time of compounds and vehicle flow at the station.

### 1.3. Data Dictionary and Time Series Variables
The **`hourly_weather_records`** table stores structured data in a continuous **hourly time series** for the London metropolitan region (*Greater London*):

| Database Field | Physical-Chemical / Weather Variable | Unit of Measurement | Importance for Emissions Research |
| :--- | :--- | :--- | :--- |
| `location_name` | Geographic reference identifier | Text (e.g. `Greater London`) | Delimitation of the climate sampling cell. |
| `forecast_timestamp` | Exact timestamp of the measurement/forecast | ISO 8601 (`YYYY-MM-DDTHH:MM`) | Time marker for correlation with sales volume/hour. |
| `temperature_celsius` | Air temperature at 2 metres height | Degrees Celsius (°C) | **Primary Variable:** Determines the VOC volatility and emission rate. |
| `apparent_temperature_celsius` | Perceived thermal sensation | Degrees Celsius (°C) | Indicator of thermal discomfort and behavioural variation. |
| `relative_humidity_percentage` | Relative air humidity at 2 metres | Percentage (%) | Modulates photochemical reactions forming tropospheric ozone ($O_3$). |
| `precipitation_mm` | Rainfall volume | Millimetres (mm) | Correlates with variations in demand and vehicle traffic. |
| `wind_speed_kmh` | Wind speed at 10 metres height | Kilometres per hour (km/h) | Defines the local dilution rate and pollutant dispersion rate. |
| `updated_at` | Date/time stamp of the synchronisation | ISO 8601 (`Timestamp`) | Guarantees auditability of the collected data version. |

---

## 2. Technical Overview for Software Engineers and Developers

### 2.1. Solution Architecture and Data Flow
Ingestion consumes the public Open-Meteo REST API synchronously, deserialises the JSON structure containing parallel arrays, and performs an **Upsert** procedure (idempotent preservation) in the PostgreSQL database.

```
[ Open-Meteo REST API ]
         │ (HTTP GET - JSON with 384h time series)
         ▼
[ OpenMeteoResponseDto ] ──────── (Jackson deserialisation of parallel arrays)
         │
         ▼
[ WeatherIngestionService ] ───── (Mapping / ISO-8601 temporal parsing)
         │
         ▼
[ HourlyWeatherRecord (JPA) ] ── (Default upsert by Location + Timestamp)
         │
         ▼
[ PostgreSQL: hourly_weather_records ]
```

### 2.2. External Endpoint Parameters (Open-Meteo API)
* **Query URL:** `https://api.open-meteo.com/v1/forecast`
* **Geographic Parameters:** `latitude=51.5074&longitude=-0.1278` (Central London).
* **Requested Metrics (`hourly`):** `temperature_2m,apparent_temperature,relative_humidity_2m,precipitation,wind_speed_10m`
* **Time Horizon:** `forecast_days=16` (Generates 384 future hourly records per run).

### 2.3. Software Component Mapping
1. **DTO (`OpenMeteoResponseDto.java`):**
   * Internal `HourlyData` structure mapped with `@JsonProperty` annotations to unpack the lists for each metric.
2. **Entity (`HourlyWeatherRecord.java`):**
   * Maps the `hourly_weather_records` table.
   * Has a composite uniqueness constraint (`@UniqueConstraint`) on the columns `(location_name, forecast_timestamp)`.
3. **Repository (`HourlyWeatherRecordRepository.java`):**
   * Declares the custom query method `findByLocationNameAndForecastTimestamp()`.
4. **Service (`WeatherIngestionService.java`):**
   * Executes the HTTP request via `RestClient`.
   * Iterates over the time series, creating or updating existing instances to prevent data duplication.
5. **Controller (`WeatherIngestionController.java`):**
   * Exposes the HTTP route `POST /api/weather-forecast/sync`.

---

## 3. Time Series, History and AI Training Strategy

### 3.1. Single Table Architecture (*Time-Series Table*)
Instead of splitting the system between "Current Weather" and "Forecast", the **Unified Time Series** pattern is used:
* As chronological time advances, data saved as "forecast" automatically becomes the application's consolidated **historical weather**.
* This model simplifies SQL queries for training Machine Learning models (e.g. Linear Regression, XGBoost, LSTM/Transformer Neural Networks) for predictive emissions calculation.

### 3.2. Retrospective Historical Load (*Historical Backfill*)
If the research team needs historical weather from previous years (e.g. 2020 to 2025) to calibrate AI models immediately:
* Open-Meteo provides the **Historical Weather API** (`https://archive-api.open-meteo.com/v1/archive`).
* The same DTO and JPA Entity can be reused to import retrospective data for multiple years without changing the database schema.

---

## 4. Execution, Validation and Test Instructions

### 4.1. How to Run the Ingestion
* **Via Swagger UI:** Open `http://localhost:8081/swagger-ui/index.html` → `weather-ingestion-controller` → `POST /api/weather-forecast/sync` → **Execute**.
* **Via cURL:**
  ```bash
  curl -X POST "http://localhost:8081/api/weather-forecast/sync"
  ```

### 4.2. SQL Validation in the Database
To confirm the integrity and total count of imported hours (expected: 384 records for 16 days):

```sql
-- Check the total count of hourly records
SELECT COUNT(*) FROM hourly_weather_records;

-- Query the time series in chronological order
SELECT location_name, forecast_timestamp, temperature_celsius, relative_humidity_percentage, wind_speed_kmh
FROM hourly_weather_records
ORDER BY forecast_timestamp ASC;
```
