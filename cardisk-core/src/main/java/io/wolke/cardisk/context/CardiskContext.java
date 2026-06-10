package io.wolke.cardisk.context;

import java.util.Map;

/**
 * The request context available inside any {@link io.wolke.cardisk.annotation.Screen}
 * handler method.
 *
 * <p>Declare it as a parameter and the framework injects it automatically:
 *
 * <pre>{@code
 * @Screen("/confirm")
 * public EndScreen confirm(CardiskContext ctx) {
 *     String phone  = ctx.msisdn;
 *     String amount = ctx.input;
 *     ctx.session.put("lastAction", "transfer");
 *     return EndScreen.of("Done!");
 * }
 * }</pre>
 *
 * <p>{@link #session} is a live mutable map backed by the session store.
 * Values stored here persist across subsequent requests within the same session.
 */
public final class CardiskContext {

    /**
     * The MSISDN (phone number) of the subscriber making the request.
     * Example: {@code "258840000001"}
     */
    public final String msisdn;

    /**
     * The unique session ID assigned by the telco gateway.
     */
    public final String sessionId;

    /**
     * The raw text typed by the user in the previous step.
     * Empty string on the very first request of a session.
     */
    public final String input;

    /**
     * Per-session key-value store persisted for the lifetime of the USSD session.
     * Use it to pass data between screens.
     *
     * <pre>{@code
     * // In /transfer screen:
     * ctx.session.put("amount", ctx.input);
     *
     * // In /transfer/confirm screen:
     * String amount = ctx.session.get("amount");
     * }</pre>
     */
    public final Map<String, String> session;

    private CardiskContext(String msisdn, String sessionId, String input, Map<String, String> session) {
        this.msisdn    = msisdn;
        this.sessionId = sessionId;
        this.input     = input != null ? input : "";
        this.session   = session;
    }

    /** Called only by the framework engine. */
    public static CardiskContext create(String msisdn, String sessionId,
                                        String input, Map<String, String> session) {
        return new CardiskContext(msisdn, sessionId, input, session);
    }
}
