package com.example.sts.common.protocol;

import com.example.sts.common.model.CommandRequest;
import com.example.sts.common.model.OperatorRole;

import java.io.Serializable;
import java.util.UUID;

/** Everything a console can send to the server. */
public sealed interface ClientMessage extends Serializable {

    /** First message of a session: identifies the operator. (A real system would authenticate.) */
    record Hello(String operator, OperatorRole role) implements ClientMessage {
    }

    /** Ask the server to send a telecommand. Answered by {@link ServerMessage.CommandResponse}. */
    record SubmitCommand(CommandRequest command) implements ClientMessage, Request {
        @Override
        public UUID requestId() {
            return command.commandId();
        }
    }

    /** Query the telemetry archive. Answered by {@link ServerMessage.TelemetryHistory}. */
    record TelemetryHistoryRequest(UUID requestId, String satelliteId, String sensor, int limit)
            implements ClientMessage, Request {
    }

    /** Polite disconnect. */
    record Goodbye() implements ClientMessage {
    }
}
