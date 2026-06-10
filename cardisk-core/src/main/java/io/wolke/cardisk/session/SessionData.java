package io.wolke.cardisk.session;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Internal session state managed by the framework.
 * Not exposed to application developers.
 */
public final class SessionData {

    public final String id;
    public final String msisdn;
    public String currentRoute = "/";

    /**
     * Ordered list of routes from the last rendered {@link io.wolke.cardisk.model.Menu}.
     * Index 0 = option "1", index 1 = option "2", etc.
     * Cleared once consumed by navigation.
     */
    public List<String> menuRoutes = null;

    /**
     * Per-session developer data store, exposed via
     * {@link io.wolke.cardisk.context.CardiskContext#session}.
     */
    public final Map<String, String> store = new HashMap<>();

    public final Instant createdAt = Instant.now();

    public SessionData(String id, String msisdn) {
        this.id     = id;
        this.msisdn = msisdn;
    }
}
