package com.example.emissionsCalculator.controller.scientific;

import com.example.emissionsCalculator.dto.scientific.ScientificRuleResponseDTO;
import com.example.emissionsCalculator.engine.scientific.generalPollution.DynamicScientificEmissionModelStrategy;
import com.example.emissionsCalculator.entity.gasStation.CmaGasStation;
import com.example.emissionsCalculator.entity.scientific.vocGasStation.ScientificModelResult;
import com.example.emissionsCalculator.entity.weather.HourlyWeatherRecord;
import com.example.emissionsCalculator.service.scientific.ScientificRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/scientific-rules")
@RequiredArgsConstructor
public class ScientificRuleController {

    private final ScientificRuleService scientificRuleService;
    private final DynamicScientificEmissionModelStrategy dynamicStrategy;

    /**
     * Endpoint for uploading the rules CSV and the scientific article PDF.
     */
    @PostMapping("/upload")
    public ResponseEntity<String> uploadRulesAndArticle(
            @RequestParam("csvFile") MultipartFile csvFile,
            @RequestParam(value = "pdfFile", required = false) MultipartFile pdfFile) {
        try {
            int rulesProcessed = scientificRuleService.processCsvAndPdfUpload(csvFile, pdfFile);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Upload completed successfully! " + rulesProcessed + " scientific rule(s) imported and PDF saved.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error while processing the upload of the scientific files: " + e.getMessage());
        }
    }

    /**
     * Endpoint for listing all registered scientific rules (via DTO).
     */
    @GetMapping
    public ResponseEntity<List<ScientificRuleResponseDTO>> getAllRules() {
        return ResponseEntity.ok(scientificRuleService.getAllRules());
    }

    /**
     * Endpoint for simulating the dynamic calculation using the MVEL engine and the saved rules.
     */
    private static final String DEFAULT_WIND_SPEED_KMH = "15.0";
    private static final String DEFAULT_TEMPERATURE_CELSIUS = "25.0";
    private static final String DEFAULT_GASOLINE_LITERS = "1000.0";
    private static final double DEFAULT_RELATIVE_HUMIDITY_PERCENTAGE = 60.0;

    @PostMapping("/simulate")
    public ResponseEntity<ScientificModelResult> simulateCalculation(
            @RequestParam(defaultValue = DEFAULT_WIND_SPEED_KMH) double windSpeedKmh,
            @RequestParam(defaultValue = DEFAULT_TEMPERATURE_CELSIUS) double temperatureCelsius,
            @RequestParam(defaultValue = DEFAULT_GASOLINE_LITERS) double gasolineLiters) {

        CmaGasStation station = new CmaGasStation();
        station.setId(1L); // Only the ID needed for the simulation is set

        HourlyWeatherRecord weather = new HourlyWeatherRecord();
        weather.setWindSpeedKmh(windSpeedKmh);
        weather.setTemperatureCelsius(temperatureCelsius);
        weather.setRelativeHumidityPercentage(DEFAULT_RELATIVE_HUMIDITY_PERCENTAGE);

        ScientificModelResult result = dynamicStrategy.calculate(
                station,
                weather,
                null,
                gasolineLiters,
                0.0,
                LocalDateTime.now()
        );

        return ResponseEntity.ok(result);
    }
}