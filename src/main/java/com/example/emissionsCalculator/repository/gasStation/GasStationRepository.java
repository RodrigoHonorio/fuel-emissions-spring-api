package com.example.emissionsCalculator.repository.gasStation;

import com.example.emissionsCalculator.entity.gasStation.GasStation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * <b>What it is:</b> Spring Data JPA repository for the GasStation entity.
 * <b>What it is for:</b> Performing write and read operations on the 'gas_stations' table (OpenStreetMap).
 * <b>Where it came from:</b> Spring Framework JpaRepository interface.
 */
@Repository
public interface GasStationRepository extends JpaRepository<GasStation, Long> {
}