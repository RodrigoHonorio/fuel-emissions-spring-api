# Technical and Scientific Documentation: Ingestion of Fuel Price Data from the CMA (Competition and Markets Authority)

---

## 1. Overview for Economic Researchers and Analysts (No Programming Required)

### 1.1. Context and Regulatory Background
The **CMA (Competition and Markets Authority)** is the United Kingdom's competition and markets regulator. Under the national retail road fuel market transparency programme (*Road Fuel Price Transparency Scheme*), the major distributors and station networks periodically report their structured location and current price data.

### 1.2. Scientific Relevance of the Data
Unlike OpenStreetMap data (which focuses on physical/geographic infrastructure), CMA data provides the **economic and temporal dimension**:
* **Price Monitoring:** Daily/weekly variation in the prices of E5 (Standard Petrol), E10 (Premium Petrol), B7 (Diesel) and SDV (Super Diesel).
* **Competition Analysis:** Study of price dispersion between different brands in metropolitan regions and on motorways.

### 1.3. Schema Data Dictionary
| CSV Field / Column | Economic / Operational Definition | Unit / Format |
| :--- | :--- | :--- |
| `site_id` | Unique identifier of the commercial establishment in the government/CMA register. | Alphanumeric string |
| `brand` | Trading brand operating the station (e.g. BP, Shell, Asda, Sainsbury's). | Text |
| `postcode` | Exact postcode of the fuel station in the United Kingdom. | UK Postcode format (e.g. SW1A 1AA) |
| `e5` / `e10` / `b7` / `sdv` | Price per litre of the respective fuels. | Numeric values in pence/pounds sterling |
| `price_change_timestamp` | Exact date and time of the last price change applied at the station. | ISO 8601 / Timestamp |

---

## 2. Procedure for Obtaining the CSV File and Configuration in the Project

To ensure the system processes up-to-date data, follow the manual or automated download steps:

### 2.1. How to Register and Obtain the Files
1. **Official Registration:** Access the official CMA portal on GOV.UK (*Temporary Road Fuel Price Transparency Scheme*).
2. **Update Subscription:** Register the research/administration team's email with the alert service, or use the API key provided by the official aggregator (FuelFinder / GOV.UK Open Data).
3. **Receiving Files:** The updated reports are made available via direct download links or attached to distribution emails in `.csv` or `.json` format.

### 2.2. Where to Place the File in the Project
After downloading the updated CSV file:

1. Navigate to the Spring Boot project's internal directory:
   ```
   src/main/resources/static.data/
   ```
2. **Naming Convention:**
   The file must be saved keeping the naming convention expected by the service, for example:
   ```
   UpdatedFuelPrice-<TIMESTAMP>.csv
   ```
   *(Current example in the project: `UpdatedFuelPrice-1791298800051.csv`)*.

---

## 3. Technical Overview for Software Engineers and Developers

### 3.1. Local File Ingestion Flow
The service reads the static file in the resources folder (*classpath/resources*), parses it line by line and persists the records in the `cma_gas_stations` table.

```
[ CSV file in resources/static.data/ ]
         │
         ▼
[ CmaGasStationIngestionService ] ── (CSV parsing / Apache Commons CSV / Jackson)
         │
         ▼
[ FuelFinderFeedDTO ] ────────────── (Temporary mapping of the rows)
         │
         ▼
[ CmaGasStation (JPA Entity) ] ───── (Type conversion and validation)
         │
         ▼
[ PostgreSQL Database ]
```

### 3.2. Software Component Mapping
1. **DTO (`FuelFinderFeedDTO.java`):** Representation of the CMA price feed schema.
2. **Entity (`CmaGasStation.java`):** Maps the `cma_gas_stations` table in PostgreSQL.
3. **Service (`CmaGasStationIngestionService.java`):**
   * Loads the resource via `ClassPathResource("static.data/UpdatedFuelPrice-....csv")`.
   * Processes the data stream with exception handling for null or empty values.
   * Saves in batches (*batch processing*) via `repository.saveAll()`.
4. **Controller (`CmaGasStationIngestionController.java`):**
   * Exposes the endpoint `POST /api/cma-gas-stations/sync`.

---

## 4. Execution and Test Instructions

### How to Run the Ingestion
* **Via Swagger UI:** Open `http://localhost:8081/swagger-ui/index.html` → `cma-gas-station-ingestion-controller` → `POST /api/cma-gas-stations/sync` → **Execute**.
* **Via cURL:**
  ```bash
  curl -X POST "http://localhost:8081/api/cma-gas-stations/sync"
  ```
