package com.example.sts.common.protocol;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.Socket;

/**
 * A bidirectional message channel over a TCP socket using Java serialization.
 * <p>
 * Deserializing untrusted bytes is dangerous, so incoming streams are restricted by an
 * {@link ObjectInputFilter} allow-list: only this project's transfer objects and a handful of
 * JDK value types may be instantiated. Everything else is rejected before construction.
 * <p>
 * {@link #send} is thread-safe; {@link #receive} must be called from a single reader thread.
 */
public final class ObjectChannel implements Closeable {

    // Note: no "maxbytes" or "maxrefs" limits. The JDK counts both cumulatively over the whole
    // life of the stream (reset() does not clear them), so on a long-lived connection they end
    // up rejecting perfectly legitimate traffic. Depth and array size are checked per graph.
    static final String FILTER_PATTERN = String.join(";",
            "maxdepth=20", "maxarray=100000",
            "com.example.sts.common.**",
            "java.lang.Enum", "java.lang.Record", "java.lang.Number", "java.lang.Double",
            "java.lang.Integer", "java.lang.Long", "java.lang.Boolean", "java.lang.String",
            "java.lang.Object",
            "java.util.UUID", "java.util.ArrayList", "java.util.CollSer",
            "java.util.ImmutableCollections$ListN", "java.util.ImmutableCollections$List12",
            "java.time.Instant", "java.time.Ser",
            "!*");

    private static final ObjectInputFilter FILTER = ObjectInputFilter.Config.createFilter(FILTER_PATTERN);

    private final Socket socket;
    private final ObjectOutputStream out;
    private final ObjectInputStream in;

    public ObjectChannel(Socket socket) throws IOException {
        this.socket = socket;
        socket.setTcpNoDelay(true);
        // Create and flush the output stream first: ObjectInputStream's constructor blocks until
        // it reads the peer's stream header, so both sides doing input-first would deadlock.
        this.out = new ObjectOutputStream(new BufferedOutputStream(socket.getOutputStream()));
        this.out.flush();
        this.in = new ObjectInputStream(new BufferedInputStream(socket.getInputStream()));
        this.in.setObjectInputFilter(FILTER);
    }

    public synchronized void send(Serializable message) throws IOException {
        out.writeObject(message);
        // Forget back-references after each message; otherwise the stream would keep every
        // object ever sent reachable (a memory leak) and resend stale copies of mutated objects.
        out.reset();
        out.flush();
    }

    public Object receive() throws IOException {
        try {
            return in.readObject();
        } catch (ClassNotFoundException | InvalidClassException e) {
            throw new IOException("Rejected or unknown message type: " + e.getMessage(), e);
        }
    }

    public String remoteAddress() {
        return String.valueOf(socket.getRemoteSocketAddress());
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}
