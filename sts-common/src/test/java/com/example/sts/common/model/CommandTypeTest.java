package com.example.sts.common.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;


class CommandTypeTest {

    @Test
    void pingDoesNotRequireArgument() {
        assertFalse(CommandType.PING.requiresArgument());
    }

    @Test
    void setModeRequiresArgument() {
        assertTrue(CommandType.SET_MODE.requiresArgument());
    }

    @Test
    void payloadOnDoesNotRequireArgument() {
        assertFalse(CommandType.PAYLOAD_ON.requiresArgument());
    }

    @Test
    void payloadOffDoesNotRequireArgument() {
        assertFalse(CommandType.PAYLOAD_OFF.requiresArgument());
    }

    @Test
    void captureImageDoesNotRequireArgument() {
        assertFalse(CommandType.CAPTURE_IMAGE.requiresArgument());
    }

    @Test
    void rebootDoesNotRequireArgument() {
        assertFalse(CommandType.REBOOT.requiresArgument());
    }
}
