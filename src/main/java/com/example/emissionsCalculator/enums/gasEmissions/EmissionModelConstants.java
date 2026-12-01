package com.example.emissionsCalculator.enums.gasEmissions;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * <b>What it is:</b> Enumeration of physical and chemical constants for the evaporative emissions model (EPA AP-42).
 * <b>What it is for:</b> Centralising scientific parameters, conversion factors and default values.
 */
@Getter
@RequiredArgsConstructor
public enum EmissionModelConstants {

    // Clima Default
    DEFAULT_TEMPERATURE_CELSIUS(15.0),
    DEFAULT_WIND_SPEED_KMH(10.0),

    // Parameters of Station
    DEFAULT_THROUGHPUT_LITERS_PER_DAY(5000.0),

    // Emission and physico-chemical factors
    SPILLAGE_FACTOR_G_PER_L(0.08),           // Fator fixo of derramamento (~0.08g/L)
    BENZENE_FRACTION_IN_VAPOR(0.01),        // ~1% benzene in the vapour fraction
    CELSIUS_TO_KELVIN_OFFSET(273.15),       // Celsius to Kelvin conversion
    GRAMS_TO_KILOGRAMS_DIVISOR(1000.0),     // Divisor for g -> kg conversion

    // EPA AP-42 and Antoine equation parameters
    ANTOINE_BASE_MULTIPLIER(10.0),
    ANTOINE_EXPONENT_FACTOR(0.04),
    EMISSION_FACTOR_MULTIPLIER(0.120),
    EMISSION_FACTOR_MOLECULAR_WEIGHT_FACTOR(66.0);

    private final double value;
}