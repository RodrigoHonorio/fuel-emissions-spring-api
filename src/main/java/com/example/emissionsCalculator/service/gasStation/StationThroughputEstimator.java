package com.example.emissionsCalculator.service.gasStation;

import com.example.emissionsCalculator.entity.gasStation.CmaGasStation;

/**
 * <b>What it is:</b> Estimator of traffic and daily fuel volume for stations.
 * <b>What it is for:</b> Automating the real litre calculation based on CMA characteristics (supermarkets, motorways, brands and location by postcode), eliminating fully static values.
 */
public class StationThroughputEstimator {

    public record FuelSplit(double gasolineLiters, double ethanolLiters, double totalLiters) {}

    /**
     * Estimates the real daily fuel volume based on CMA characteristics and location.
     */
    public static FuelSplit estimateThroughput(CmaGasStation station) {
        if (station == null) {
            return new FuelSplit(4050.0, 450.0, 4500.0); // Integrated safe fallback
        }

        double baseDailyLiters;

        // 1. Stations of Autoestrada (Motorway)
        if (Boolean.TRUE.equals(station.getIsMotorwayServiceStation())) {
            baseDailyLiters = 22000.0;
        }
        // 2. Stations of Supermercados
        else if (Boolean.TRUE.equals(station.getIsSupermarketServiceStation())) {
            baseDailyLiters = 18000.0;
        }
        // 3. Marcas principais conhecidas
        else if (station.getBrandName() != null && matchesMajorBrand(station.getBrandName())) {
            baseDailyLiters = 9000.0;
        }
        // 4. Stations independentes / menores
        else {
            baseDailyLiters = 3500.0;
        }

        // Demographic adjustment by postcode (central London zones have higher turnover)
        if (station.getPostcode() != null) {
            String pc = station.getPostcode().trim().toUpperCase();
            if (pc.startsWith("EC") || pc.startsWith("WC") || pc.startsWith("SW1") || pc.startsWith("W1")) {
                baseDailyLiters *= 1.25; // +25% traffic in the financial/tourist centre
            }
        }

        // Default UK split: ~90% Petrol (E10) and ~10% Ethanol/Blends, corrected
        double gasoline = baseDailyLiters * 0.90;
        double ethanol = baseDailyLiters * 0.10;

        return new FuelSplit(gasoline, ethanol, baseDailyLiters);
    }

    private static boolean matchesMajorBrand(String brand) {
        String upper = brand.toUpperCase();
        return upper.contains("BP") || upper.contains("SHELL") || upper.contains("ESSO") ||
                upper.contains("TEXACO") || upper.contains("JET");
    }
}