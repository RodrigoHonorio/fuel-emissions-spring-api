package com.example.emissionsCalculator.repository.scientific.generalPollution;

import com.example.emissionsCalculator.entity.scientific.generalPollution.ScientificRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * <b>What it is:</b> JPA repository for the ScientificRule entity.
 */
@Repository
public interface ScientificRuleRepository extends JpaRepository<ScientificRule, Long> {

    /**
     * Finds a specific rule by its text ID (e.g. CETESB_01).
     */
    Optional<ScientificRule> findByRuleId(String ruleId);

    /**
     * Lists all rules associated with a specific target pollutant.
     */
    List<ScientificRule> findByTargetPollutant(String targetPollutant);
}
