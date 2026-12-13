package com.example.sts.common.model;

public enum CommandStatus {

    // Passed validation and authorization on the ground.
    ACCEPTED,

    // Refused validation and authorization on the ground. Terminal command.
    REJECTED,

    // Waiting for the satellite to come into view of a ground station
    QUEUED,

    // Transmitted to the satellite through a ground station.
    UPLINKED,

    // Executed successfully on board. Terminal command.
    EXECUTED,

    // Received on board but could not be executed. Terminal command.
    FAILED,

    // Not uplinked before its time-to-live elapsed. Terminal command.
    EXPIRED;

    public boolean isTerminal() {
        return this == REJECTED || this == EXECUTED || this == FAILED || this == EXPIRED;
    }
}
