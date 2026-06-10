package io.wolke.cardisk.session;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory session store. Thread-safe.
 *
 * <p>For production with multiple nodes, extend this bean with a
 * Redis-backed implementation and annotate it
 * {@code @Alternative @Priority(1)}.
 */
@ApplicationScoped
public class SessionStore {

    private final ConcurrentHashMap<String, SessionData> sessions = new ConcurrentHashMap<>();

    /**
     * Returns an existing session or creates a new one.
     *
     * @param sessionId the telco-assigned session identifier
     * @param msisdn    the subscriber phone number
     */
    public SessionData getOrCreate(String sessionId, String msisdn) {
        return sessions.computeIfAbsent(sessionId,
                id -> new SessionData(id, msisdn));
    }

    /** Retrieves an existing session; returns {@code null} if not found. */
    public SessionData get(String sessionId) {
        return sessions.get(sessionId);
    }

    /**
     * Removes and discards a session. Called automatically when
     * an {@link io.wolke.cardisk.model.EndScreen} is returned.
     */
    public void remove(String sessionId) {
        sessions.remove(sessionId);
    }

    /** Returns the number of currently active sessions. */
    public int size() {
        return sessions.size();
    }
}
