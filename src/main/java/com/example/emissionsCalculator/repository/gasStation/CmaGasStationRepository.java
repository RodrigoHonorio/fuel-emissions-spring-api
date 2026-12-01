package com.example.emissionsCalculator.repository.gasStation;

import com.example.emissionsCalculator.entity.gasStation.CmaGasStation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * <b>What it is:</b> Spring Data JPA repository for the CmaGasStation entity.
 * <b>What it is for:</b> Performing CRUD operations and custom searches in the 'cma_gas_stations' table.
 * <b>Where it came from:</b> Spring Framework JpaRepository interface.
 */
@Repository
public interface CmaGasStationRepository extends JpaRepository<CmaGasStation, Long> {

    /**
     * <b>What it is:</b> Spring Data derived query.
     * <b>What it is for:</b> Finding the CMA station by its unique 'nodeId' identifier to avoid duplications.
     * <b>Where it came from:</b> Automatic mapping of Spring Data JPA.
     */
    Optional<CmaGasStation> findByNodeId(String nodeId);
}