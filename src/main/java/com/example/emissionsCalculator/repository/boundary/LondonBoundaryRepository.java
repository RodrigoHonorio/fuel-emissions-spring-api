package com.example.emissionsCalculator.repository.boundary;

import com.example.emissionsCalculator.entity.boundary.LondonBoundary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * <b>What it is:</b> JPA repository for the LondonBoundary entity.
 * <b>What it is for:</b> Querying registered boundaries by the borough code for idempotent update.
 */
@Repository
public interface LondonBoundaryRepository extends JpaRepository<LondonBoundary, Long> {

    Optional<LondonBoundary> findByBoroughCode(String boroughCode);
}
