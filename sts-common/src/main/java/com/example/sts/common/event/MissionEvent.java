package com.example.sts.common.event;

import java.io.Serializable;

/**
 * Events published to operator consoles. The hierarchy is sealed so a client
 * can handle it with an exhaustive {@code switch}: adding an event type becomes
 * a compile error everywhere it is not handled.
 */
public sealed interface MissionEvent extends Event, Serializable
    permits SatellitePositionEvent, ContactEvent, TelemetryEvent,
            SatelliteStatusEvent, CommandStatusEvent, AlertEvent {

    /**
     * The satellite the event is concerned with.
     */
    String satelliteId();
}
