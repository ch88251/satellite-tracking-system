package com.example.sts.common.model;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertAll;


@DisplayName("CommandRequest")
class CommandRequestTest {

    private static final UUID COMMAND_ID =
            UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

    private static final String SATELLITE_ID = "SAT-001";
    private static final CommandType TYPE = CommandType.SET_MODE;
    private static final String ARGUMENT = "NOMINAL";
    private static final String OPERATOR = "operator1";

    @ParameterizedTest(name = "Should create request for {0}")
    @EnumSource(CommandType.class)
    void shouldCreateRequestForEveryCommandType(CommandType type) {
        String argument = type.requiresArgument() ? "NOMINAL" : null;

        var request = CommandRequest.of(
                SATELLITE_ID,
                type,
                argument,
                OPERATOR
        );

        assertAll(
                () -> assertNotNull(request.commandId()),
                () -> assertEquals(SATELLITE_ID, request.satelliteId()),
                () -> assertEquals(type, request.type()),
                () -> assertEquals(argument, request.argument()),
                () -> assertEquals(OPERATOR, request.operator())
        );
    }

    @ParameterizedTest(name = "{0} should accept a null argument")
    @EnumSource(
        value = CommandType.class,
        names = {
            "PING",
            "PAYLOAD_ON",
            "PAYLOAD_OFF",
            "CAPTURE_IMAGE",
            "REBOOT"
        }
    )
    void shouldAcceptNullArgument(CommandType type) {
        var request = CommandRequest.of(
                SATELLITE_ID,
                type,
                null,
                OPERATOR
        );

        assertNull(request.argument());
    }

    @ParameterizedTest(name = "Should preserve request data for {0}")
    @EnumSource(CommandType.class)
    void shouldPreserveRequestDataWhenReplacingOperator(CommandType type) {
        String argument = type.requiresArgument() ? "NOMINAL" : null;

        var original = CommandRequest.of(
                SATELLITE_ID,
                type,
                argument,
                OPERATOR
        );

        var updated = original.withOperator("authenticatedUser");

        assertAll(
                () -> assertNotSame(original, updated),
                () -> assertEquals(original.commandId(), updated.commandId()),
                () -> assertEquals(original.satelliteId(), updated.satelliteId()),
                () -> assertEquals(original.type(), updated.type()),
                () -> assertEquals(original.argument(), updated.argument()),
                () -> assertEquals("authenticatedUser", updated.operator()),
                () -> assertEquals(OPERATOR, original.operator())
        );
    }

    @Test
    void ofGivesUniqueIdsWithEachInvocation() {
        var request1 = CommandRequest.of(
                SATELLITE_ID,
                CommandType.PING,
                null,
                OPERATOR
        );
        var request2 = CommandRequest.of(
                SATELLITE_ID,
                CommandType.PING,
                null,
                OPERATOR
        );

        assertNotEquals(request1.commandId(), request2.commandId());
    }

    @Test
    void nullTypeShouldThrow() {
        assertThrows(NullPointerException.class, () -> CommandRequest.of(
                SATELLITE_ID,
                null,
                null,
                OPERATOR
        ));
    }

    @Test
    void nullSatelliteIdShouldThrow() {
        assertThrows(NullPointerException.class, () -> CommandRequest.of(
                null,
                CommandType.PING,
                null,
                OPERATOR
        ));
    }    

    @Test
    void nullIdShouldThrow() {
        assertThrows(NullPointerException.class,
                () -> new CommandRequest(null, SATELLITE_ID, CommandType.PING, null, OPERATOR));
    }    
}
