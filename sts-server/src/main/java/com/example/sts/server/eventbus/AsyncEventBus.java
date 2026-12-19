package com.example.sts.server.eventbus;

import com.example.sts.common.event.Event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Asynchronous {@link EventBus}. Every subscriber owns a <em>mailbox</em>: a single-threaded
 * executor. That gives three properties worth knowing about:
 * <ul>
 *   <li>publishers never block on, or are broken by, slow or failing consumers;</li>
 *   <li>each subscriber sees events in publication order, and never two at once, so handler
 *       code needs no locking for its own state;</li>
 *   <li>different subscribers run concurrently.</li>
 * </ul>
 * Mailboxes are unbounded here; a production system would bound them and decide what to drop.
 */
public final class AsyncEventBus implements EventBus, AutoCloseable {

    private static final Logger LOG = Logger.getLogger(AsyncEventBus.class.getName());

    private final List<Mailbox<?>> mailboxes = new CopyOnWriteArrayList<>();
    private final AtomicLong published = new AtomicLong();
    private final AtomicLong failures = new AtomicLong();

    @Override
    public void publish(Event event) {
        published.incrementAndGet();
        for (Mailbox<?> mailbox : mailboxes) {
            mailbox.offer(event);
        }
    }

    @Override
    public <E extends Event> Subscription subscribe(Class<E> type, String name, EventHandler<? super E> handler) {
        Mailbox<E> mailbox = new Mailbox<>(type, name, handler);
        mailboxes.add(mailbox);
        return () -> {
            mailboxes.remove(mailbox);
            mailbox.executor.shutdown();
        };
    }

    public long publishedCount() {
        return published.get();
    }

    public long failureCount() {
        return failures.get();
    }

    public int subscriberCount() {
        return mailboxes.size();
    }

    @Override
    public void close() throws InterruptedException {
        for (Mailbox<?> mailbox : mailboxes) {
            mailbox.executor.shutdown();
        }
        for (Mailbox<?> mailbox : mailboxes) {
            mailbox.executor.awaitTermination(2, TimeUnit.SECONDS);
        }
        mailboxes.clear();
    }

    private final class Mailbox<E extends Event> {
        private final Class<E> type;
        private final String name;
        private final EventHandler<? super E> handler;
        private final ExecutorService executor;

        Mailbox(Class<E> type, String name, EventHandler<? super E> handler) {
            this.type = type;
            this.name = name;
            this.handler = handler;
            this.executor = Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "bus-" + name);
                t.setDaemon(true);
                return t;
            });
        }

        void offer(Event event) {
            if (!type.isInstance(event) || executor.isShutdown()) {
                return;
            }
            E typed = type.cast(event);
            try {
                executor.execute(() -> deliver(typed));
            } catch (java.util.concurrent.RejectedExecutionException e) {
                // Subscription cancelled concurrently: dropping the event is the intended outcome.
            }
        }

        private void deliver(E event) {
            try {
                handler.onEvent(event);
            } catch (Exception e) {
                failures.incrementAndGet();
                LOG.log(Level.WARNING, "Subscriber '" + name + "' failed on " + event, e);
            }
        }
    }
}
