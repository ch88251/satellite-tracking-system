package com.example.sts.common.event;

import java.time.Instant;

/**
 * Ground-computed position of a satellite (orbit propogation), independent of 
 * radio contact.
 */
public record SatellitePositionEvent(String satelliteId, double latitudeDeg,
        double longitudeDeg, double altitudeKm, Instant timestamp) implements MissionEvent {
}
