package com.example.sts.common.protocol;

import com.example.sts.common.event.ContactEvent;
import com.example.sts.common.event.TelemetryEvent;
import com.example.sts.common.model.CommandRequest;
import com.example.sts.common.model.CommandType;
import com.example.sts.common.model.ContactType;
import com.example.sts.common.model.GroundStationInfo;
import com.example.sts.common.model.OperatorRole;
import com.example.sts.common.model.SatelliteInfo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ObjectChannelTest {

    private ServerSocket server;
    private ObjectChannel client;
    private ObjectChannel peer;

    @BeforeEach
    void connect() throws Exception {
        server = new ServerSocket(0);
        var accepted = new java.util.concurrent.CompletableFuture<Socket>();
        Thread.ofVirtual().start(() -> {
            try {
                accepted.complete(server.accept());
            } catch (IOException e) {
                accepted.completeExceptionally(e);
            }
        });
        Socket socket = new Socket("localhost", server.getLocalPort());
        // Each side constructs its channel concurrently: the constructors exchange stream headers.
        var peerFuture = java.util.concurrent.CompletableFuture.supplyAsync(() -> {
            try {
                return new ObjectChannel(accepted.get());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        client = new ObjectChannel(socket);
        peer = peerFuture.get();
    }

    @AfterEach
    void close() throws IOException {
        client.close();
        peer.close();
        server.close();
    }

    @Test
    void roundTripsEveryKindOfProtocolMessage() throws IOException {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        List<ServerMessage> messages = List.of(
                new ServerMessage.Welcome(
                        List.of(new SatelliteInfo("S1", "Sat", 500, 97, 94.6)),
                        List.of(new GroundStationInfo("G", "Ground", 10, 20, 5)),
                        new ArrayList<>(List.of(new ContactEvent("S1", "G", ContactType.AOS, 12.5, now))),
                        List.of("A", "B"), now, 30),
                new ServerMessage.TelemetryHistory(UUID.randomUUID(), "S1", "A",
                        List.of(new TelemetryEvent("S1", "G", "A", 1.5, "V", now, now.plusSeconds(60)))),
                new ServerMessage.CommandResponse(UUID.randomUUID(), true, "ok"),
                new ServerMessage.ErrorMessage("boom"));
        for (ServerMessage m : messages) {
            peer.send(m);
            assertEquals(m, client.receive());
        }
        ClientMessage cmd = new ClientMessage.SubmitCommand(CommandRequest.of("S1", CommandType.PING, null, "me"));
        client.send(cmd);
        assertEquals(cmd, peer.receive());
        client.send(new ClientMessage.Hello("me", OperatorRole.OBSERVER));
        assertEquals(new ClientMessage.Hello("me", OperatorRole.OBSERVER), peer.receive());
    }

    @Test
    void longLivedConnectionKeepsWorkingPastSeveralMegabytes() throws IOException {
        Instant now = Instant.now();
        List<TelemetryEvent> batch = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            batch.add(new TelemetryEvent("S1", "G", "SENSOR_" + i, i, "V", now, now));
        }
        // ~200 x 100 bytes x 300 messages = several MB over one stream
        for (int i = 0; i < 300; i++) {
            ServerMessage m = new ServerMessage.TelemetryHistory(UUID.randomUUID(), "S1", "X", List.copyOf(batch));
            peer.send(m);
            assertEquals(m, client.receive());
        }
    }

    @Test
    void rejectsClassesOutsideTheAllowList() throws IOException {
        HashMap<String, String> notAllowed = new HashMap<>();
        notAllowed.put("k", "v");
        peer.send(notAllowed);
        assertThrows(IOException.class, client::receive);
    }
}
