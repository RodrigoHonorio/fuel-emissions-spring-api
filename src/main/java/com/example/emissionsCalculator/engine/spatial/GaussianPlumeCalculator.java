package com.example.emissionsCalculator.engine.spatial;

import com.example.emissionsCalculator.dto.spatial.PlumePointDTO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class GaussianPlumeCalculator {

    private static final double DEFAULT_WIND_SPEED_MS = 2.0;
    private static final double DEFAULT_WIND_DIRECTION = 0.0; // North
    private static final int MAX_DISTANCE_METERS = 800; // Maximum plume reach (downwind)
    private static final int STEP_METERS = 40;

    /**
     * Calculates the atmospheric dispersion points of a point source via the Gaussian Plume Model.
     *
     * @param sourceLat Latitude of the emitting station
     * @param sourceLon Longitude of the emitting station
     * @param emissionRate Q (pollutant emission rate in g/s)
     * @param windSpeedKmh Wind speed in km/h
     * @param windDirectionDeg Wind source direction in degrees (0° to 360°)
     * @return List of plume points with their respective concentrations and distances from the axes
     */
    public List<PlumePointDTO> calculatePlume(
            double sourceLat,
            double sourceLon,
            double emissionRate,
            Double windSpeedKmh,
            Double windDirectionDeg
    ) {
        List<PlumePointDTO> plumePoints = new ArrayList<>();

        // Handling for missing or zero wind
        double speedMs = (windSpeedKmh != null && windSpeedKmh > 0.1) ? (windSpeedKmh / 3.6) : DEFAULT_WIND_SPEED_MS;
        double dirDeg = (windDirectionDeg != null) ? windDirectionDeg : DEFAULT_WIND_DIRECTION;

        // Inverts the wind direction to calculate the direction towards which the pollution is blown
        double blowAngleRad = Math.toRadians((dirDeg + 180.0) % 360.0);

        for (double x = STEP_METERS; x <= MAX_DISTANCE_METERS; x += STEP_METERS) {
            // Empirical Pasquill-Gifford urban dispersion parameters (Class D - Neutral)
            double sigmaY = 0.16 * x * Math.pow(1.0 + 0.0001 * x, -0.5);
            double sigmaZ = 0.14 * x * Math.pow(1.0 + 0.0003 * x, -0.5);

            for (double y = -3.0 * sigmaY; y <= 3.0 * sigmaY; y += stepMeters / 2.0) {
                // Simplified Gaussian equation at ground level (z = 0, h = 0)
                double concentration = (emissionRate / (Math.PI * speedMs * sigmaY * sigmaZ))
                        * Math.exp(-0.5 * Math.pow(y / sigmaY, 2.0));

                if (concentration > 0.01) {
                    // Rotation to align with the wind vector
                    double dx = x * Math.sin(blowAngleRad) + y * Math.cos(blowAngleRad);
                    double dy = x * Math.cos(blowAngleRad) - y * Math.sin(blowAngleRad);

                    // Projection into geographic coordinates
                    double pointLat = sourceLat + (dy / 111320.0);
                    double pointLon = sourceLon + (dx / (111320.0 * Math.cos(Math.toRadians(sourceLat))));

                    // Maps to PlumePointDTO with 5 fields
                    plumePoints.add(new PlumePointDTO(
                            pointLat,
                            pointLon,
                            concentration,
                            x, // downwindDistanceMeters
                            y  // crosswindDistanceMeters
                    ));
                }
            }
        }

        return plumePoints;
    }
}