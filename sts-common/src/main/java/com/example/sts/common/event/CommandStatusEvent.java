package com.example.sts.common.event;

import com.example.sts.common.model.CommandStatus;
import com.example.sts.common.model.CommandType;

import java.time.Instant;
import java.util.UUID;

/**
 * A telecommand moved to a new lifecycle state
 */
public record CommandStatusEvent(UUID commandId, String satelliteId, 
        CommandType commandType, CommandStatus status, String detail,
        String operator, Instant timestamp) implements MissionEvent {
}
