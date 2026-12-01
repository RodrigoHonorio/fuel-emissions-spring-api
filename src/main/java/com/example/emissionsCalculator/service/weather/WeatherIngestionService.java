package com.example.emissionsCalculator.service.weather;

import com.example.emissionsCalculator.dto.weather.OpenMeteoResponseDTO;
import com.example.emissionsCalculator.entity.weather.HourlyWeatherRecord;
import com.example.emissionsCalculator.repository.weather.HourlyWeatherRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * <b>What it is:</b> Service of ingestion e synchronisation of data weather.
 * <b>What it is for:</b> Querying the Open-Meteo API for the next 16 days (384 hours) and saving/updating the records in the database.
 * <b>Where it came from:</b> Call to the public Open-Meteo API via RestClient.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherIngestionService {

    private final HourlyWeatherRecordRepository repository;
    private final RestClient restClient = RestClient.create();

    /** Central coordinates of Greater London. */
    private static final String LATITUDE = "51.5074";
    private static final String LONGITUDE = "-0.1278";
    private static final String LOCATION_NAME = "Greater London";

    /** Open-Meteo endpoint configured for 16 days of hour-by-hour forecast. */
    private static final String OPEN_METEO_URL = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=" + LATITUDE +
            "&longitude=" + LONGITUDE +
            "&hourly=temperature_2m,apparent_temperature,relative_humidity_2m,precipitation,wind_speed_10m" +
            "&forecast_days=16";

    /**
     * <b>What it is:</b> Method main of weather synchronisation.
     * <b>What it is for:</b> Fazer o download of the 384 hours of data e atualizar/inserir no PostgreSQL.
     * @return Quantidade of records hourly processed successfully.
     */
    @Transactional
    public int syncWeatherForecast() {
        log.info("⏳ Fetching Open-Meteo weather forecast data for {}...", LOCATION_NAME);

        try {
            OpenMeteoResponseDTO response = restClient.get()
                    .uri(OPEN_METEO_URL)
                    .retrieve()
                    .body(OpenMeteoResponseDTO.class);

            if (response == null || response.hourly() == null || response.hourly().time() == null) {
                log.warn("⚠️ Response null or empty received of the Open-Meteo API.");
                return 0;
            }

            var hourly = response.hourly();
            List<String> times = hourly.time();
            List<HourlyWeatherRecord> recordsToSave = new ArrayList<>();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

            for (int i = 0; i < times.size(); i++) {
                LocalDateTime forecastTimestamp = LocalDateTime.parse(times.get(i), formatter);

                // Upsert: Look up if a hour already exists; if it does not exist, creates a new
                HourlyWeatherRecord record = repository
                        .findByLocationNameAndForecastTimestamp(LOCATION_NAME, forecastTimestamp)
                        .orElse(HourlyWeatherRecord.builder()
                                .locationName(LOCATION_NAME)
                                .forecastTimestamp(forecastTimestamp)
                                .build());

                record.setTemperatureCelsius(getSafeValue(hourly.temperature2m(), i));
                record.setApparentTemperatureCelsius(getSafeValue(hourly.apparentTemperature(), i));
                record.setRelativeHumidityPercentage(getSafeValue(hourly.relativeHumidity2m(), i));
                record.setPrecipitationMm(getSafeValue(hourly.precipitation(), i));
                record.setWindSpeedKmh(getSafeValue(hourly.windSpeed10m(), i));
                record.setUpdatedAt(LocalDateTime.now());

                recordsToSave.add(record);
            }

            repository.saveAll(recordsToSave);
            log.info("✅ Weather synchronisation completed! {} hours of data of clima updated in the database.", recordsToSave.size());
            return recordsToSave.size();

        } catch (Exception e) {
            log.error("❌ Error while synchronising data weather: {}", e.getMessage(), e);
            throw new RuntimeException("Failure in the weather synchronisation: " + e.getMessage());
        }
    }

    private Double getSafeValue(List<Double> list, int index) {
        if (list != null && index < list.size()) {
            return list.get(index);
        }
        return null;
    }
}
