package com.example.sts.server.eventbus;

import com.example.sts.common.event.Event;

@FunctionalInterface
public interface EventHandler<E extends Event> {
    void onEvent(E event) throws Exception;
}
