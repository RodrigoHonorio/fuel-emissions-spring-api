package com.example.emissionsCalculator.service.system;

import com.example.emissionsCalculator.service.airQualityStation.AirQualityStationIngestionService;
import com.example.emissionsCalculator.service.boundary.LondonBoundaryIngestionService;
import com.example.emissionsCalculator.engine.gasEmissions.StationEmissionsCalculatorService;
import com.example.emissionsCalculator.service.gasStation.CmaGasStationIngestionService;
import com.example.emissionsCalculator.service.gasStation.OsmGasStationIngestionService;
import com.example.emissionsCalculator.service.weather.WeatherIngestionService;
import com.example.emissionsCalculator.service.spatial.SpatialHotspotService;
import com.example.emissionsCalculator.engine.scientific.vocGasStation.StationEmissionsEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MasterDataSyncService {

    private final LondonBoundaryIngestionService boundaryService;
    private final CmaGasStationIngestionService cmaService;
    private final OsmGasStationIngestionService osmService;
    private final AirQualityStationIngestionService airQualityService;
    private final WeatherIngestionService weatherService;
    private final StationEmissionsCalculatorService emissionsCalculatorService;
    private final StationEmissionsEngine scientificEmissionsEngine;
    private final SpatialHotspotService spatialHotspotService;

    public String executeFullDataPipeline() {
        log.info("🚀 Starting a pipeline complete of synchronisation of the system...");
        StringBuilder summary = new StringBuilder("=== REPORT DE EXECUTION ===\n");

        try {
            int boundaries = boundaryService.syncLondonBoundaries();
            summary.append("1. London boroughs: ").append(boundaries).append(" processed.\n");

            int cmaCount = cmaService.syncCmaGasStations();
            summary.append("2. Stations CMA: ").append(cmaCount).append(" saved.\n");

            int osmCount = osmService.syncOsmGasStationsForLondon();
            summary.append("3. Stations OSM: ").append(osmCount).append(" saved.\n");

            int airStations = airQualityService.syncStations();
            int hourlyAirQualityCount = airQualityService.syncHourlyAirQualityPastWeek();
            summary.append("4. Stations Qualidade Ar: ").append(airStations)
                    .append(" (Records hourly 7 days: ").append(hourlyAirQualityCount).append(").\n");

            int weatherCount = weatherService.syncWeatherForecast();
            summary.append("5. Data of Clima: ").append(weatherCount).append(" records updated.\n");

            emissionsCalculatorService.calculateEmissionsForPastWeek();
            summary.append("6. Historical Emissions Calculation (7 days): Completed successfully.\n");

            scientificEmissionsEngine.executeCurrentHourModels();
            summary.append("7. Modelos S.P.I.R.E (CETESB): Completed successfully.\n");

            int hotspotsCount = spatialHotspotService.generateAndSaveHotspots();
            summary.append("8. Critical Spatial Hotspots: ").append(hotspotsCount).append(" detected and saved.\n");

            log.info("✅ Pipeline executed successfully!");
            return summary.toString();

        } catch (Exception e) {
            log.error("❌ Failure critical in the pipeline of synchronisation: ", e);
            throw new RuntimeException("Error to the executar pipeline master: " + e.getMessage(), e);
        }
    }

    public Map<String, Object> executeFullPipelineMap() {
        log.info("🚀 Starting a pipeline complete of synchronisation of the system (Format JSON)...");
        long startTime = System.currentTimeMillis();
        Map<String, Object> report = new HashMap<>();

        try {
            int boundaries = boundaryService.syncLondonBoundaries();
            int cmaCount = cmaService.syncCmaGasStations();
            int osmCount = osmService.syncOsmGasStationsForLondon();
            int airStations = airQualityService.syncStations();
            int hourlyAirQualityCount = airQualityService.syncHourlyAirQualityPastWeek();
            int weatherCount = weatherService.syncWeatherForecast();

            emissionsCalculatorService.calculateEmissionsForPastWeek();

            int hotspotsCount = spatialHotspotService.generateAndSaveHotspots();

            try {
                scientificEmissionsEngine.executeCurrentHourModels();
                report.put("scientificModelsStatus", "SUCCESS");
            } catch (Exception e) {
                log.warn("⚠️ Warning: Failure in the scientific models: {}", e.getMessage());
                report.put("scientificModelsStatus", "FAILED: " + e.getMessage());
            }

            long executionTime = System.currentTimeMillis() - startTime;

            report.put("status", "SUCCESS");
            report.put("executionTimeMs", executionTime);
            report.put("boundariesProcessed", boundaries);
            report.put("cmaStationsProcessed", cmaCount);
            report.put("osmStationsProcessed", osmCount);
            report.put("airStationsProcessed", airStations);
            report.put("hourlyAirQualityRecordsProcessed", hourlyAirQualityCount);
            report.put("weatherRecordsUpdated", weatherCount);
            report.put("spatialHotspotsDetected", hotspotsCount);

            log.info("✅ JSON pipeline executed successfully in {} ms!", executionTime);
            return report;

        } catch (Exception e) {
            log.error("❌ Failure critical in the pipeline of synchronisation JSON: ", e);
            throw new RuntimeException("Error to the executar pipeline master: " + e.getMessage(), e);
        }
    }
}