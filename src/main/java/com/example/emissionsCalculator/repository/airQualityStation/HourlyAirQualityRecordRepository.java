package com.example.emissionsCalculator.repository.airQualityStation;

import com.example.emissionsCalculator.entity.airQualityStation.HourlyAirQualityRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <b>What it is:</b> JPA repository for the HourlyAirQualityRecord entity.
 * <b>What it is for:</b> Persistence and retrieval of pollution time series.
 */
@Repository
public interface HourlyAirQualityRecordRepository extends JpaRepository<HourlyAirQualityRecord, Long> {

    List<HourlyAirQualityRecord> findByMeasurementTimestampBetween(LocalDateTime startTimestamp, LocalDateTime endTimestamp);

    List<HourlyAirQualityRecord> findByAirQualityStationIdAndMeasurementTimestampBetween(
            Long stationId, LocalDateTime startTimestamp, LocalDateTime endTimestamp
    );
}