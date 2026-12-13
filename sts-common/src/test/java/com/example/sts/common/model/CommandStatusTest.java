package com.example.sts.common.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.example.sts.common.model.CommandStatus;

public class CommandStatusTest {

    @Test
    void testCommandStatusAccepted() {
      assertFalse(CommandStatus.ACCEPTED.isTerminal());
    }

    @Test
    void testCommandStatusRejected() {
      assertTrue(CommandStatus.REJECTED.isTerminal());
    }

    @Test
    void testCommandStatusQueued() {
      assertFalse(CommandStatus.QUEUED.isTerminal());
    }

    @Test
    void testCommandStatusUplinked() {
      assertFalse(CommandStatus.UPLINKED.isTerminal());
    }

    @Test
    void testCommandStatusExecuted() {
      assertTrue(CommandStatus.EXECUTED.isTerminal());
    }

    @Test
    void testCommandStatusFailed() {
      assertTrue(CommandStatus.FAILED.isTerminal());
    }

    @Test
    void testCommandStatusExpired() {
      assertTrue(CommandStatus.EXPIRED.isTerminal());
    }

}
