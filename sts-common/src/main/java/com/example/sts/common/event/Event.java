package com.example.sts.common.event;

import java.time.Instant;

/**
 * Root of every event that travels on an event bus. Server-internal events implement this
 * directly; events that may leave the server implement {@link MissionEvent}.
 */
public interface Event {
    /** Simulation time at which the event happened. */
    Instant timestamp();
}
