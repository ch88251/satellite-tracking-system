package com.example.sts.server.eventbus;

/** Handle returned by {@link EventBus#subscribe}; cancelling it stops delivery. */
public interface Subscription extends AutoCloseable {
    void cancel();

    @Override
    default void close() {
        cancel();
    }
}
