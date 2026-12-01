package com.example.emissionsCalculator.dto.scientific;

import java.time.LocalDateTime;

/**
 * <b>What it is:</b> DTO for transferring scientific rule data and article metadata.
 */
public record ScientificRuleResponseDTO(
        Long id,
        String ruleId,
        String ruleName,
        String articleName,
        String pdfFileName,
        Boolean hasPdfAttached,
        String targetPollutant,
        String inputVariables,
        String mvelFormula,
        String unitOfMeasure,
        String description,
        LocalDateTime createdAt
) {}