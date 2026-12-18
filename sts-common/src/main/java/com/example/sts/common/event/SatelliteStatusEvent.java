package com.example.sts.common.event;

import com.example.sts.common.model.SatelliteMode;

import java.time.Instant;

/**
 * Health summary derived on the ground from a downlinked housekeeping frame
 */
public record SatelliteStatusEvent(String satelliteId, SatelliteMode mode, 
        double batteryPercent, double temperatureC, boolean payloadOn, 
        int bufferedSamples, Instant timestamp) implements MissionEvent {
}
