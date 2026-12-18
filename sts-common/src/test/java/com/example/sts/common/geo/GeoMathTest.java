package com.example.sts.common.geo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeoMathTest {

    @Test
    void lowEarthOrbitPeriodIsAboutNinetyTwoMinutes() {
        assertEquals(92.6, GeoMath.orbitalPeriodSeconds(420) / 60, 0.3);
    }

    @Test
    void satelliteOverheadIsAtNinetyDegreesElevation() {
        assertEquals(90, GeoMath.elevationDeg(10, 20, 10, 20, 500), 1e-6);
        assertTrue(GeoMath.elevationDeg(10, 20, -60, -150, 500) < 0, "antipode is below the horizon");
    }

    @Test
    void coverageRadiusMatchesElevationMask() {
        double radius = GeoMath.coverageHalfAngleDeg(550, 10);
        double[] edge = GeoMath.destination(0, 0, 90, radius);
        assertEquals(10, GeoMath.elevationDeg(0, 0, edge[0], edge[1], 550), 0.01);
    }    
    
}
