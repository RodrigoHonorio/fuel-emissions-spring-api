package com.example.emissionsCalculator.repository.airQualityStation;

import com.example.emissionsCalculator.entity.airQualityStation.AirQualityStation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * <b>What it is:</b> JPA repository for the AirQualityStation entity.
 * <b>What it is for:</b> Queries optimised by siteCode for idempotent upsert.
 */
@Repository
public interface AirQualityStationRepository extends JpaRepository<AirQualityStation, Long> {

    Optional<AirQualityStation> findBySiteCode(String siteCode);

    List<AirQualityStation> findBySiteCodeIn(List<String> siteCodes);
}