package com.example.emissionsCalculator.service.gasEmissions.calculator;

import com.example.emissionsCalculator.enums.gasEmissions.EmissionModelConstants;
import com.example.emissionsCalculator.entity.gasEmissions.GasStationEmission;

import java.time.LocalDateTime;

/**
 * <b>What it is:</b> Isolated physico-chemical calculator for evaporative emissions.
 * <b>What it is for:</b> Running the EPA AP-42 mathematical equations without coupling to the Spring service layer.
 */
public class EvaporativeEmissionsCalculator {

    private EvaporativeEmissionsCalculator() {
        // Private constructor for a utility class
    }

    /**
     * Calculates the True Vapour Pressure (kPa) via the adapted Antoine equation.
     */
    public static double calculateTrueVaporPressure(double temperatureCelsius) {
        return EmissionModelConstants.ANTOINE_BASE_MULTIPLIER.getValue()
                * Math.exp(EmissionModelConstants.ANTOINE_EXPONENT_FACTOR.getValue() * temperatureCelsius);
    }

    /**
     * Calcula o Fator of Emission by Evaporation (g/L).
     */
    public static double calculateEmissionFactor(double temperatureCelsius, double trueVaporPressure) {
        double tempKelvin = temperatureCelsius + EmissionModelConstants.CELSIUS_TO_KELVIN_OFFSET.getValue();
        return (EmissionModelConstants.EMISSION_FACTOR_MULTIPLIER.getValue()
                * trueVaporPressure
                * EmissionModelConstants.EMISSION_FACTOR_MOLECULAR_WEIGHT_FACTOR.getValue()) / tempKelvin;
    }

    /**
     * Instantiates and calculates the GasStationEmission object for a given fuel station.
     */
    public static GasStationEmission calculateForStation(long stationId,
                                                         double tempC,
                                                         double windKmh,
                                                         double throughputLiters,
                                                         double emissionFactor,
                                                         LocalDateTime timestamp) {

        double evaporativeVocKg = (emissionFactor * throughputLiters)
                / EmissionModelConstants.GRAMS_TO_KILOGRAMS_DIVISOR.getValue();

        double spillageVocKg = (EmissionModelConstants.SPILLAGE_FACTOR_G_PER_L.getValue() * throughputLiters)
                / EmissionModelConstants.GRAMS_TO_KILOGRAMS_DIVISOR.getValue();

        double totalVocKg = evaporativeVocKg + spillageVocKg;

        double benzeneGrams = totalVocKg
                * EmissionModelConstants.GRAMS_TO_KILOGRAMS_DIVISOR.getValue()
                * EmissionModelConstants.BENZENE_FRACTION_IN_VAPOR.getValue();

        return GasStationEmission.builder()
                .gasStationId(stationId)
                .calculationTimestamp(timestamp)
                .temperatureCelsius(tempC)
                .windSpeedKmh(windKmh)
                .estimatedDailyThroughputLiters(throughputLiters)
                .evaporativeVocKg(evaporativeVocKg)
                .spillageVocKg(spillageVocKg)
                .totalVocKg(totalVocKg)
                .benzeneEmissionsG(benzeneGrams)
                .build();
    }
}
