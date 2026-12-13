package com.example.sts.common.model;

import java.io.Serializable;
import java.util.UUID;
import java.util.Objects;


public record CommandRequest(UUID commandId, String satelliteId, CommandType type, 
        String argument, String operator) implements Serializable {

    public CommandRequest {
        Objects.requireNonNull(commandId, "commandId");
        Objects.requireNonNull(satelliteId, "satelliteId");
        Objects.requireNonNull(type, "type");
    }

    public static CommandRequest of(String satelliteId, CommandType type,
            String argument, String operator) {
        return new CommandRequest(UUID.randomUUID(), satelliteId, type, argument, operator);
    }

    public CommandRequest withOperator(String authenticatedOperator) {
        return new CommandRequest(commandId, satelliteId, type, argument, authenticatedOperator);
    }
}
