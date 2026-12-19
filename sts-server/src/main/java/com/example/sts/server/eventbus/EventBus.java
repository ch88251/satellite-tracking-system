package com.example.sts.server.eventbus;

import com.example.sts.common.event.Event;

/**
 * Publish/subscribe backbone of the ground segment: the in-process equivalent of a JMS topic.
 * Publishers never know who consumes their events, which keeps the components decoupled.
 */
public interface EventBus {

    /** Deliver the event to every subscriber whose type is assignable from the event's class. */
    void publish(Event event);

    /**
     * Register a handler for an event type (and its subtypes).
     *
     * @param name a label used in logs and thread names
     */
    <E extends Event> Subscription subscribe(Class<E> type, String name, EventHandler<? super E> handler);
}
