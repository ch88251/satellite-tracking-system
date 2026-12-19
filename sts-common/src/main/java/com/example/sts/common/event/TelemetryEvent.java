package com.example.sts.common.event;

import java.time.Instant;

/**
 * One sensor value received on the ground. {@code sampledAt} is when the 
 * satellite measured it, {@code timestamp} is when it reached the ground;
 * the difference shows store-and-forward delay.
 */
public record TelemetryEvent(String satelliteId, String groundStationId, String sensor, double value,
                             String unit, Instant sampledAt, Instant timestamp) implements MissionEvent {
}
