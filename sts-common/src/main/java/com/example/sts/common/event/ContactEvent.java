package com.example.sts.common.event;

import com.example.sts.common.model.ContactType;

import java.time.Instant;

/**
 * A ground station acquired (AOS) or lost (LOS) radio contact with a satellite.
 */
public record ContactEvent(String satelliteId, String groundStationId, 
        ContactType type, double elevationDeg, Instant timestamp) implements MissionEvent {
}
