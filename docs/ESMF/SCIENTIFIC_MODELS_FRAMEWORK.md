# Technical Documentation: Extensible Framework of Scientific Emission Models (SCIENTIFIC_MODELS_FRAMEWORK.md)

## 1. Overview and Architecture Principles

The Extensible Framework of Scientific Emission Models was developed to allow the integration, parallel execution and comparison of multiple scientific articles and methodologies for estimating Volatile Organic Compounds (VOCs) at fuel stations, without compromising the application's core domain entities or tables.

### Fundamental Design Principles

**Strategy Pattern:** Complete abstraction of the calculation through the `EmissionModelStrategy` interface.

**Non-Invasive Persistence (Domain Isolation):** The system's official tables (`cma_gas_stations` and `gas_station_emissions`) remain the read sources of truth. All simulation results, deltas and variations are saved exclusively in the dedicated `scientific_model_results` table.

**Dynamic Orchestration Engine:** The `StationEmissionsEngine` service automatically discovers all active implementations in the Spring context and executes them in batches.

**Feature Toggles via Configuration:** Each scientific model has individual governance via `application.properties` using the `@ConditionalOnProperty` annotation, allowing simulations to be enabled or disabled without code changes or recompilation.

## 2. Package and Component Structure

```
src/main/java/com/example/emissionsCalculator/
└── scientific/
    └── vocGasStation/
        ├── engine/
        │   ├── EmissionModelStrategy.java
        │   └── StationEmissionsEngine.java
        ├── entity/
        │   └── ScientificModelResult.java
        ├── repository/
        │   └── ScientificModelResultRepository.java
        └── models/
            └── CetesbEmissionModel.java
```

## 3. Data Model (Table `scientific_model_results`)

The table was designed to act as a central repository of experimental simulation time series.

| Column | SQL Type | Description |
| :---- | :---- | :---- |
| `id` | BIGINT (PK) | Auto-incrementing primary key of the experimental record. |
| `gas_station_id` | BIGINT | Identifier of the CMA fuel station analysed. |
| `model_name` | VARCHAR(100) | Name/code of the scientific model (e.g. `CETESB_2015_REFUELING`). |
| `calculation_timestamp` | TIMESTAMP | Date and time stamp of when the simulation was executed. |
| `temperature_celsius` | DOUBLE PRECISION | Ambient temperature (°C) recorded at the time of calculation. |
| `gasoline_throughput_liters` | DOUBLE PRECISION | Daily petrol volume considered in the model ($L$). |
| `ethanol_throughput_liters` | DOUBLE PRECISION | Daily ethanol volume considered in the model ($L$). |
| `baseline_voc_kg` | DOUBLE PRECISION | VOC emissions from the official EPA AP-42 reference base ($kg$). |
| `refueling_voc_kg` | DOUBLE PRECISION | Additional VOC emissions calculated by the scientific article ($kg$). |
| `calculated_total_voc_kg` | DOUBLE PRECISION | Re-estimated total emissions from the model ($Baseline + Refueling$). |
| `delta_voc_kg` | DOUBLE PRECISION | Absolute difference in VOC mass relative to the base ($kg$). |
| `delta_percentage` | DOUBLE PRECISION | Percentage variation ($Status\ \% = \frac{Delta}{Baseline} \times 100$). |

## 4. Complete Infrastructure Source Code

### 4.1. Strategy Interface (EmissionModelStrategy.java)

```java
package com.example.emissionsCalculator.scientific.vocGasStation.engine;

import com.example.emissionsCalculator.entity.gasEmissions.GasStationEmission;
import com.example.emissionsCalculator.entity.gasStation.CmaGasStation;
import com.example.emissionsCalculator.entity.weather.HourlyWeatherRecord;
import com.example.emissionsCalculator.scientific.vocGasStation.entity.ScientificModelResult;

import java.util.List;

/**
 * <b>What it is:</b> Universal contract for scientific emission calculation strategies.
 * <b>What it is for:</b> Standardising the input and output signature for any integrated scientific article.
 */
public interface EmissionModelStrategy {

    /**
     * Returns the identifier name of the scientific model.
     */
    String getModelName();

    /**
     * Runs the experimental calculation for a collection of fuel stations.
     */
    List<ScientificModelResult> calculate(
            List<CmaGasStation> stations,
            HourlyWeatherRecord weather,
            List<GasStationEmission> baselineEmissions
    );
}
```

### 4.2. Persistence Entity (ScientificModelResult.java)

```java
package com.example.emissionsCalculator.scientific.vocGasStation.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * <b>What it is:</b> JPA entity for storing experimental results.
 * <b>What it is for:</b> Saving scientific model calculations in a dedicated structure without changing the core domain.
 */
@Entity
@Table(name = "scientific_model_results", indexes = {
        @Index(name = "idx_scientific_station_model", columnList = "gas_station_id, model_name, calculation_timestamp DESC")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScientificModelResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gas_station_id", nullable = false)
    private Long gasStationId;

    @Column(name = "model_name", nullable = false, length = 100)
    private String modelName;

    @Column(name = "calculation_timestamp", nullable = false)
    private LocalDateTime calculationTimestamp;

    @Column(name = "temperature_celsius")
    private Double temperatureCelsius;

    @Column(name = "gasoline_throughput_liters")
    private Double gasolineThroughputLiters;

    @Column(name = "ethanol_throughput_liters")
    private Double ethanolThroughputLiters;

    @Column(name = "baseline_voc_kg", nullable = false)
    private Double baselineVocKg;

    @Column(name = "refueling_voc_kg", nullable = false)
    private Double refuelingVocKg;

    @Column(name = "calculated_total_voc_kg", nullable = false)
    private Double calculatedTotalVocKg;

    @Column(name = "delta_voc_kg", nullable = false)
    private Double deltaVocKg;

    @Column(name = "delta_percentage", nullable = false)
    private Double deltaPercentage;
}
```

### 4.3. JPA Repository (ScientificModelResultRepository.java)

```java
package com.example.emissionsCalculator.scientific.vocGasStation.repository;

import com.example.emissionsCalculator.scientific.vocGasStation.entity.ScientificModelResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScientificModelResultRepository extends JpaRepository<ScientificModelResult, Long> {

    List<ScientificModelResult> findByModelNameOrderByCalculationTimestampDesc(String modelName);

    List<ScientificModelResult> findByGasStationIdOrderByCalculationTimestampDesc(Long gasStationId);
}
```

### 4.4. Framework Orchestrator (StationEmissionsEngine.java)

```java
package com.example.emissionsCalculator.scientific.vocGasStation.engine;

import com.example.emissionsCalculator.entity.gasEmissions.GasStationEmission;
import com.example.emissionsCalculator.entity.gasStation.CmaGasStation;
import com.example.emissionsCalculator.entity.weather.HourlyWeatherRecord;
import com.example.emissionsCalculator.scientific.vocGasStation.entity.ScientificModelResult;
import com.example.emissionsCalculator.scientific.vocGasStation.repository.ScientificModelResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <b>What it is:</b> Orchestrator engine of the scientific models framework.
 * <b>What it is for:</b> Dynamically injecting all active strategies and managing isolated batch execution.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StationEmissionsEngine {

    private final List<EmissionModelStrategy> activeStrategies;
    private final ScientificModelResultRepository resultRepository;

    public void runExperimentalModels(
            List<CmaGasStation> stations,
            HourlyWeatherRecord weather,
            Map<Long, GasStationEmission> baselineMap
    ) {
        if (activeStrategies.isEmpty()) {
            log.info("ℹ️ No experimental scientific model enabled in the environment.");
            return;
        }

        log.info("🧪 Running {} active scientific model(s)...", activeStrategies.size());

        List<GasStationEmission> baselineList = new ArrayList<>(baselineMap.values());
        List<ScientificModelResult> resultsToSave = new ArrayList<>();

        for (EmissionModelStrategy strategy : activeStrategies) {
            log.info("▶️ Processing strategy: [{}]", strategy.getModelName());
            List<ScientificModelResult> modelResults = strategy.calculate(stations, weather, baselineList);
            resultsToSave.addAll(modelResults);
        }

        if (!resultsToSave.isEmpty()) {
            resultRepository.saveAll(resultsToSave);
            log.info("✅ Total of {} results saved in the 'scientific_model_results' table!", resultsToSave.size());
        }
    }
}
```

## 5. Governance and Configuration (application.properties)

Each model's activation is managed declaratively:

```properties
# Enables the CETESB model (2015) for calculating refuelling losses
scientific.model.cetesb2015.enabled=true

# Example for future new models:
# scientific.model.european_stage2.enabled=false
```

## 6. Audit and Analysis SQL Queries

### Grouping by Simulation Batch

```sql
SELECT
    calculation_timestamp,
    model_name,
    COUNT(*) AS total_stations_processed
FROM scientific_model_results
GROUP BY calculation_timestamp, model_name
ORDER BY calculation_timestamp DESC;
```

### Latest Simulation Query

```sql
SELECT
    gas_station_id,
    model_name,
    baseline_voc_kg AS base_epa_kg,
    refueling_voc_kg AS refueling_increase_kg,
    calculated_total_voc_kg AS cetesb_total_kg,
    ROUND(delta_percentage::numeric, 2) || '%' AS percentage_increase,
    calculation_timestamp
FROM scientific_model_results
WHERE calculation_timestamp = (SELECT MAX(calculation_timestamp) FROM scientific_model_results)
ORDER BY gas_station_id ASC;
```
