package com.example.emissionsCalculator.service.boundary;

import com.example.emissionsCalculator.dto.boundary.OnsBoroughFeatureDTO;
import com.example.emissionsCalculator.dto.boundary.OnsBoroughResponseDTO;
import com.example.emissionsCalculator.entity.boundary.LondonBoundary;
import com.example.emissionsCalculator.enums.boundary.LondonBoundaryApi;
import com.example.emissionsCalculator.repository.boundary.LondonBoundaryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * <b>What it is:</b> Service responsible for the business logic of geographic data import.
 * <b>What it is for:</b> Connecting to the external ONS API, fetching the London polygons and persisting them in PostgreSQL.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LondonBoundaryIngestionService {

    private final LondonBoundaryRepository repository;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestClient restClient = RestClient.create();

    @Transactional
    public int syncLondonBoundaries() {
        log.info("⏳ Baixando limits geographic of London via ONS API...");

        try {
            // Busca as configuration centralizadas no enum
            LondonBoundaryApi apiConfig = LondonBoundaryApi.ONS_ARCGIS_DISTRICTS;

            OnsBoroughResponseDTO response = restClient.get()
                    .uri(apiConfig.getBaseUrl(), uriBuilder -> uriBuilder
                            .queryParam("where", apiConfig.getWhereClause())
                            .queryParam("outFields", "*")
                            .queryParam("outSR", apiConfig.getOutSr())
                            .queryParam("f", apiConfig.getFormat())
                            .build())
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) SpringBoot/3.x")
                    .header("Accept", "application/geo+json, application/json")
                    .retrieve()
                    .body(OnsBoroughResponseDTO.class);

            if (response == null || response.features() == null || response.features().isEmpty()) {
                log.warn("⚠️ No limit geographic retornado by the API of the ONS.");
                return 0;
            }

            List<LondonBoundary> boundariesToSave = new ArrayList<>();

            for (OnsBoroughFeatureDTO feature : response.features()) {
                if (feature.properties() != null && feature.properties().boroughCode() != null) {

                    String boroughCode = feature.properties().boroughCode();
                    String boroughName = feature.properties().boroughName();

                    // Converts the geometry object into a JSON String to save in the JSONB column of the database
                    String geometryJson = objectMapper.writeValueAsString(feature.geometry());

                    LondonBoundary boundary = repository.findByBoroughCode(boroughCode)
                            .orElse(LondonBoundary.builder()
                                    .boroughCode(boroughCode)
                                    .build());

                    boundary.setBoroughName(boroughName);
                    boundary.setGeojsonGeometry(geometryJson);
                    boundary.setUpdatedAt(LocalDateTime.now());

                    boundariesToSave.add(boundary);
                }
            }

            repository.saveAll(boundariesToSave);
            log.info("✅ Synchronisation completed successfully! {} boroughs saved.", boundariesToSave.size());
            return boundariesToSave.size();

        } catch (HttpClientErrorException e) {
            log.error("❌ O ArcGIS/ONS respondeu com error status {}. Detalhes: {}",
                    e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Error retornado by the ArcGIS: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            log.error("❌ Failure in the ingestion of the limits geographic of London: {}", e.getMessage(), e);
            throw new RuntimeException("Error in the ingestion GeoJSON of the ONS: " + e.getMessage(), e);
        }
    }
}