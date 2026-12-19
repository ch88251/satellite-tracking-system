package com.example.sts.common.protocol;

import com.example.sts.common.event.ContactEvent;
import com.example.sts.common.event.MissionEvent;
import com.example.sts.common.event.TelemetryEvent;
import com.example.sts.common.model.GroundStationInfo;
import com.example.sts.common.model.SatelliteInfo;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Everything the server can send to a console. */
public sealed interface ServerMessage extends Serializable {

    /** Reply to {@link ClientMessage.Hello}: the static configuration and a snapshot of live state. */
    record Welcome(List<SatelliteInfo> satellites, List<GroundStationInfo> groundStations,
                   List<ContactEvent> activeContacts, List<String> sensors, Instant simulationTime,
                   double timeScale) implements ServerMessage {
    }

    /** Push notification of a mission event (the "topic" side of the protocol). */
    record EventNotification(MissionEvent event) implements ServerMessage {
    }

    /** Synchronous answer to a command submission: accepted for processing, or refused. */
    record CommandResponse(UUID requestId, boolean accepted, String reason)
            implements ServerMessage, Response {
    }

    record TelemetryHistory(UUID requestId, String satelliteId, String sensor, List<TelemetryEvent> samples)
            implements ServerMessage, Response {
    }

    record ErrorMessage(String message) implements ServerMessage {
    }
}
