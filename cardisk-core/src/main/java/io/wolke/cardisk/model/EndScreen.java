package io.wolke.cardisk.model;

/**
 * A USSD screen that shows a final message and terminates the session.
 *
 * <p>After this response is sent, the framework destroys the session state.
 * The handset will display a session-ended indicator (behaviour varies by telco).
 *
 * <pre>{@code
 * @Screen("/balance")
 * public EndScreen balance(CardiskContext ctx) {
 *     return EndScreen.of("Your balance is $" + accounts.getBalance(ctx.msisdn));
 * }
 * }</pre>
 */
public final class EndScreen implements UssdResult {

    private final String message;

    private EndScreen(String message) {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("EndScreen message must not be blank");
        }
        this.message = message;
    }

    /**
     * Creates an EndScreen with the given message.
     *
     * @param message text displayed on the handset before the session closes
     */
    public static EndScreen of(String message) {
        return new EndScreen(message);
    }

    public String getMessage() { return message; }
}
