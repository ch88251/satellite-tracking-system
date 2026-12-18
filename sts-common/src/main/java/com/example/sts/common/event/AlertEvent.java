package com.example.sts.common.event;

import com.example.sts.common.model.Severity;

import java.time.Instant;

/**
 * Something an operator should look at: limit violation, autonomous safe mode, data loss...
 */
public record AlertEvent(String satelliteId, Severity severity, String message,
        Instant timestamp) implements MissionEvent {
}
