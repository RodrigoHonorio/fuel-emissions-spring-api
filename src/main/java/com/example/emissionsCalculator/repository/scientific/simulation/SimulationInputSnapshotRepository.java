package com.example.emissionsCalculator.repository.scientific.simulation;

import com.example.emissionsCalculator.entity.scientific.simulation.SimulationInputSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SimulationInputSnapshotRepository extends JpaRepository<SimulationInputSnapshot, Long> {
    // JpaRepository already provides saveAll() automatically for this entity
}