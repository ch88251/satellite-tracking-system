package com.example.sts.server.eventbus;

import com.example.sts.common.event.AlertEvent;
import com.example.sts.common.event.Event;
import com.example.sts.common.event.MissionEvent;
import com.example.sts.common.model.Severity;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AsyncEventBusTest {

    record Ping(int n, Instant timestamp) implements Event {
    }

    private static AlertEvent alert(String text) {
        return new AlertEvent("S1", Severity.INFO, text, Instant.EPOCH);
    }

    @Test
    void deliversInPublicationOrderPerSubscriber() throws Exception {
        try (AsyncEventBus bus = new AsyncEventBus()) {
            List<Integer> received = new CopyOnWriteArrayList<>();
            CountDownLatch done = new CountDownLatch(1000);
            bus.subscribe(Ping.class, "ordered", p -> {
                received.add(p.n());
                done.countDown();
            });
            for (int i = 0; i < 1000; i++) {
                bus.publish(new Ping(i, Instant.EPOCH));
            }
            assertTrue(done.await(5, TimeUnit.SECONDS));
            for (int i = 0; i < 1000; i++) {
                assertEquals(i, received.get(i));
            }
        }
    }

    @Test
    void routesBySupertypeAndIgnoresOtherTypes() throws Exception {
        try (AsyncEventBus bus = new AsyncEventBus()) {
            CountDownLatch missionEvents = new CountDownLatch(1);
            List<Event> pings = new CopyOnWriteArrayList<>();
            bus.subscribe(MissionEvent.class, "missions", e -> missionEvents.countDown());
            bus.subscribe(Ping.class, "pings", pings::add);
            bus.publish(alert("hello"));
            assertTrue(missionEvents.await(2, TimeUnit.SECONDS));
            Thread.sleep(50);
            assertTrue(pings.isEmpty());
        }
    }

    @Test
    void aFailingSubscriberDoesNotAffectOthers() throws Exception {
        try (AsyncEventBus bus = new AsyncEventBus()) {
            CountDownLatch healthy = new CountDownLatch(2);
            bus.subscribe(AlertEvent.class, "broken", e -> {
                throw new IllegalStateException("bug in a consumer");
            });
            bus.subscribe(AlertEvent.class, "healthy", e -> healthy.countDown());
            bus.publish(alert("one"));
            bus.publish(alert("two"));
            assertTrue(healthy.await(2, TimeUnit.SECONDS));
        }
    }

    @Test
    void cancelledSubscriptionStopsDelivery() throws Exception {
        try (AsyncEventBus bus = new AsyncEventBus()) {
            List<AlertEvent> received = new CopyOnWriteArrayList<>();
            Subscription s = bus.subscribe(AlertEvent.class, "temp", received::add);
            s.cancel();
            bus.publish(alert("ignored"));
            Thread.sleep(50);
            assertTrue(received.isEmpty());
            assertEquals(0, bus.subscriberCount());
        }
    }
}
