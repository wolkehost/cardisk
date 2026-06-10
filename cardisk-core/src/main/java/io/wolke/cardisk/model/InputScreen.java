package io.wolke.cardisk.model;

/**
 * A USSD screen that shows a text prompt and waits for the user to type input.
 *
 * <p>When the user responds, the session continues at {@code nextRoute},
 * and the typed value is available via {@link io.wolke.cardisk.context.CardiskContext#input}.
 *
 * <pre>{@code
 * @Screen("/transfer")
 * public InputScreen transfer() {
 *     return InputScreen.of("Enter amount to transfer:", "/transfer/confirm");
 * }
 *
 * @Screen("/transfer/confirm")
 * public EndScreen confirm(CardiskContext ctx) {
 *     service.transfer(ctx.msisdn, Double.parseDouble(ctx.input));
 *     return EndScreen.of("Transfer of $" + ctx.input + " was successful.");
 * }
 * }</pre>
 */
public final class InputScreen implements UssdResult {

    private final String prompt;
    private final String nextRoute;

    private InputScreen(String prompt, String nextRoute) {
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("Prompt must not be blank");
        }
        if (nextRoute == null || !nextRoute.startsWith("/")) {
            throw new IllegalArgumentException("nextRoute must start with '/': " + nextRoute);
        }
        this.prompt = prompt;
        this.nextRoute = nextRoute;
    }

    /**
     * Creates an InputScreen with the given prompt and the route that
     * will handle the user's response.
     *
     * @param prompt    text displayed on the handset
     * @param nextRoute route to invoke after the user types input
     */
    public static InputScreen of(String prompt, String nextRoute) {
        return new InputScreen(prompt, nextRoute);
    }

    public String getPrompt() { return prompt; }
    public String getNextRoute() { return nextRoute; }
}
