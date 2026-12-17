package com.example.sts.common.model;

import java.io.Serializable;

/** 
 * Transfer Object describing a satellite of the constellation. 
 */
public record SatelliteInfo(String id, String name, double altitudeKm, 
        double inclinationDeg, double periodMinutes) implements Serializable {
}
