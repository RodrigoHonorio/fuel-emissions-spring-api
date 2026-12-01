# Technical and Scientific Documentation: Temporal Simulation Engine, Dynamic MVEL Rules and Security Hardening (`DYNAMIC_SIMULATION_AND_SECURITY_FRAMEWORK.md`)

---

## 1. Overview for Researchers, Analysts and Developers

### 1.1. Context and Objectives of the New Feature

When developing high-precision environmental monitoring systems, the ability to test scientific models described in academic articles (in PDF format) dynamically — without recompiling the Java source code — is a critical advantage.

The ecosystem has now been expanded to integrate a **dynamic execution engine based on MVEL (MVFLEX Expression Language)** coupled with a **bidirectional temporal simulation pipeline (Past/Lookback + Future/Forecast)**. A **preventive security validation and sanitisation layer** has also been implemented, ensuring that no hostile or malicious code is injected through the CSV rule files or attached scientific articles.

### 1.2. Role of Each Profile in the Ecosystem

* **Scientists and Environmental Analysts:** Can submit new scientific articles in PDF together with parameterised formulas in CSV files, defining custom simulation windows (e.g. impact analysis of 4 days in the past and a forecast for 3 days in the future) to evaluate pollutant variation (*Delta VOC*, *Benzene*, *PM10*, *NOX*) across more than 275 fuel stations in Greater London.

* **Security Analysts / Engineers:** Rely on the strict validation layer based on a blacklist of sensitive operating system and Java reflection terms, mitigating remote code execution (*RCE*) risks.

* **Backend Programmers:** Highly decoupled architecture using Spring Boot 3, JPA/PostgreSQL, asynchronous processing via `CompletableFuture` and transactional background workers (`SimulationExecutorWorker`).

---

## 2. What Has Been Implemented (Main Features)

### 2.1. Security Hardening and File Sanitisation (`ScientificRuleService`)

Before any mathematical rule is saved in the database or interpreted by the engine, the service rigorously validates:

1. **MIME Type and Extension Validation:** Only files with `.csv` (or `.txt`) and `.pdf` extensions are accepted, rejecting executables or disguised malicious extensions.

2. **MVEL Code Injection Filter (`validateMvelFormulaSafety`):** Analyses the mathematical formula for sensitive Java or operating system terms, immediately blocking expressions containing keywords such as:

* `runtime`, `processbuilder`, `system`, `class`, `constructor`, `eval`, `exec`, `file`, `thread`, `reflect`.

### 2.2. Temporal Simulation with Custom Windows (`TemporalSimulationService` & `SimulationExecutorWorker`)

The system now supports advanced temporal simulation batches through the `/api/simulations/run` endpoint:

* **Input Parameters:** `batchName` (batch name), `forecastDays` (days in the future, e.g. 3) and `lookbackDays` (days in the past, e.g. 4).

* **Asynchronous Processing (`@Async` / `CompletableFuture`):** The heavy calculation runs in the background so it does not block the server's HTTP threads.

* **Input Snapshots and Pollutant Results:** For each hour of the timeline and each CMA station, the engine records a `SimulationInputSnapshot` (temperature, wind, humidity, throughput) and the respective `SimulationPollutantResult` (calculated values, baseline, absolute delta and percentage change).

---

## 3. Explanation of the AI Model / Dynamic Rules Engine and Why It Is Used

### 3.1. What Is the MVEL Engine in the Project?

Although MVEL is not a Deep Learning neural network, it acts as the system's **inference and symbolic computation core** (often categorised as a high-performance dynamic rules and expressions engine in JVM environments).

### 3.2. Why Use This Model Instead of Hardcoded Code?

1. **Extreme Scientific Flexibility:** Scientists change mathematical equations and emission factors directly in tables or CSV files without needing software engineers to rewrite Java classes and deploy again.
2. **Performance with Pre-Compilation (`MVEL.compileExpression`):** The engine pre-compiles formulas into in-memory bytecode structures before the massive per-station/hour simulation loop, guaranteeing execution speed close to that of native Java code.
3. **Domain Isolation (Logical Sandbox):** Formulas run in a controlled context (`Map<String, Object> contextVariables`), with access only to the injected weather and operational variables (temperature, wind, humidity, petrol volume), protecting the server against improper access to memory or disk resources.

---

## 4. Package and Component Structure of the New Module

```text
src/main/java/com/example/emissionsCalculator/
├── controller/scientific/
│   ├── ScientificRuleController.java
│   └── SimulationBatchController.java
├── service/scientific/
│   ├── ScientificRuleService.java
│   └── simulation/
│       ├── TemporalSimulationService.java
│       └── SimulationExecutorWorker.java
├── entity/scientific/
│   ├── generalPollution/
│   │   └── ScientificRule.java
│   └── simulation/
│       ├── SimulationBatch.java
│       ├── SimulationInputSnapshot.java
│       └── SimulationPollutantResult.java
└── repository/scientific/
    ├── generalPollution/
    │   └── ScientificRuleRepository.java
    └── simulation/
        ├── SimulationBatchRepository.java
        ├── SimulationInputSnapshotRepository.java
        └── SimulationPollutantResultRepository.java
```

---

## 5. Data Model (PostgreSQL Tables)

### 1. Table `scientific_rules` (Rule and PDF Storage)

| Column | SQL Type | Description |
| --- | --- | --- |
| `id` | `BIGSERIAL` (PK) | Auto-incrementing primary key |
| `rule_id` | `VARCHAR(100)` (UK) | Unique text identifier of the rule (e.g. `CETESB_01`) |
| `rule_name` | `VARCHAR(200)` | Descriptive name of the scientific rule |
| `article_name` | `VARCHAR(255)` | Title of the reference scientific article |
| `pdf_content` | `BYTEA` | Full binary of the scientific article in PDF |
| `target_pollutant` | `VARCHAR(50)` | Target pollutant calculated (e.g. `VOC`, `BENZENE`, `PM10`) |
| `mvel_formula` | `TEXT` | Mathematical expression interpreted by the MVEL engine |
| `unit_of_measure` | `VARCHAR(50)` | Unit of measurement of the result (e.g. `kg`, `g`, `ug/m3`) |

### 2. Table `simulation_batches` (Temporal Simulation Batches)

| Column | SQL Type | Description |
| --- | --- | --- |
| `id` | `BIGSERIAL` (PK) | Identifier of the simulation batch |
| `batch_name` | `VARCHAR(200)` | Descriptive batch name (e.g. `Simulacao_Lookback_4d`) |
| `horizon_type` | `VARCHAR(50)` | Type of time horizon (`FORECAST_3_DAYS`, `HOURLY_24H`) |
| `lookback_days` | `INTEGER` | Number of retrospective historical days analysed |
| `history_start_time` | `TIMESTAMP` | Exact start of the past window |
| `end_forecast_time` | `TIMESTAMP` | Exact end of the future window |
| `status` | `VARCHAR(30)` | Execution state (`SUCCESS`, `PROCESSING`, `FAILED`) |

---

## 6. Key Implemented Code Excerpts

### A. Security and Rule Validation (`ScientificRuleService.java`)

```java
@Transactional
public int processCsvAndPdfUpload(MultipartFile csvFile, MultipartFile pdfFile) {
    validateFilesSecurity(csvFile, pdfFile); // Validates .csv and .pdf extensions

    int count = 0;
    try {
        byte[] pdfBytes = (pdfFile != null && !pdfFile.isEmpty()) ? pdfFile.getBytes() : null;
        String pdfName = (pdfFile != null) ? pdfFile.getOriginalFilename() : null;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(csvFile.getInputStream(), StandardCharsets.UTF_8))) {
            String line = br.readLine(); // Skips header
            if (line == null) return 0;

            while ((line = br.readLine()) != null) {
                String[] cols = line.split("[,;]", -1);
                if (cols.length < 7) continue;

                String ruleId = cols[0].trim();
                String mvelFormula = cols[5].trim();

                validateMvelFormulaSafety(mvelFormula); // Blocks hostile code

                ScientificRule rule = ruleRepository.findByRuleId(ruleId).orElse(new ScientificRule());
                rule.setRuleId(ruleId);
                rule.setRuleName(cols[1].trim());
                rule.setArticleName(cols[2].trim());
                rule.setTargetPollutant(cols[3].trim());
                rule.setInputVariables(cols[4].trim());
                rule.setMvelFormula(mvelFormula);
                rule.setUnitOfMeasure(cols[6].trim());
                if (pdfBytes != null) {
                    rule.setPdfContent(pdfBytes);
                    rule.setPdfFileName(pdfName);
                }
                ruleRepository.save(rule);
                count++;
            }
        }
        return count;
    } catch (SecurityException ex) {
        log.error("SECURITY ALERT: Hostile upload attempt: {}", ex.getMessage());
        throw ex;
    } catch (Exception e) {
        throw new RuntimeException("Failure importing: " + e.getMessage());
    }
}

private void validateMvelFormulaSafety(String formula) {
    String lowerFormula = formula.toLowerCase();
    List<String> dangerousKeywords = List.of(
            "runtime", "processbuilder", "system", "class",
            "constructor", "eval", "exec", "file", "thread", "reflect"
    );
    for (String keyword : dangerousKeywords) {
        if (lowerFormula.contains(keyword)) {
            throw new SecurityException("Restricted term detected in the MVEL formula: '" + keyword + "'");
        }
    }
}
```

---

## 7. Execution, Test and Audit Instructions (cURL & SQL)

### 1. Secure Upload of Scientific Rules and PDF Article

```powershell
curl.exe -X POST "http://localhost:8080/api/scientific-rules/upload" -F "csvFile=@regras_cientificas.csv" -F "pdfFile=@article.pdf"
```

### 2. Running the Temporal Simulation (4 Past Days + 3 Future Days)

```powershell
curl.exe -X POST "http://localhost:8080/api/simulations/run?batchName=Simulacao_Lookback_4d_Forecast_3d&forecastDays=3&lookbackDays=4"
```

### 3. Audit SQL Queries for the Simulation Results

```sql
-- Check the state of the executed simulation batches
SELECT id, batch_name, horizon_type, lookback_days, status, history_start_time, end_forecast_time
FROM simulation_batches
ORDER BY execution_timestamp DESC;

-- Query the pollutant results calculated by the MVEL engine in the most recent batch
SELECT
    r.step_timestamp,
    r.rule_id,
    r.target_pollutant,
    ROUND(r.calculated_value::numeric, 4) AS calculated_val,
    ROUND(r.delta_percentage::numeric, 2) || '%' AS delta_pct,
    r.unit_of_measure
FROM simulation_pollutant_results r
WHERE r.simulation_batch_id = (SELECT MAX(id) FROM simulation_batches)
LIMIT 50;
```
