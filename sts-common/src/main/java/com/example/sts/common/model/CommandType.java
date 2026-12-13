package com.example.sts.common.model;

public enum CommandType {

    PING(false, "Connectivity check, satellite answers with a pong"),
    SET_MODE(true, "Change operating mode (argument: NOMINAL, SAFE, MAINTENANCE)"),
    PAYLOAD_ON(false, "Power the imaging payload"),
    PAYLOAD_OFF(false, "Power down the imaging payload"),
    CAPTURE_IMAGE(false, "Capture an image (payload must be on)"),
    REBOOT(false, "Reboot the on-board computer (restricted to flight directors)");

    private final boolean requiresArgument;
    private final String description;

    CommandType(boolean requiresArgument, String description) {
        this.requiresArgument = requiresArgument;
        this.description = description;
    }

    public boolean requiresArgument() {
        return requiresArgument;
    }

    public String description() {
        return description;
    }
}
