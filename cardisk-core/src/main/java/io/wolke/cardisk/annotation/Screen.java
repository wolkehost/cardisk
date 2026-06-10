package io.wolke.cardisk.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method as a USSD screen handler for the given route path.
 *
 * <p>The annotated method must return one of:
 * <ul>
 *   <li>{@link io.wolke.cardisk.model.Menu} — shows a numbered menu, session continues</li>
 *   <li>{@link io.wolke.cardisk.model.InputScreen} — shows a prompt, waits for user input</li>
 *   <li>{@link io.wolke.cardisk.model.EndScreen} — shows a message, session ends</li>
 * </ul>
 *
 * <p>The method may optionally declare a single {@link io.wolke.cardisk.context.CardiskContext}
 * parameter. The framework injects it automatically.
 *
 * <pre>{@code
 * @Screen("/balance")
 * public EndScreen balance(CardiskContext ctx) {
 *     return EndScreen.of("Your balance: $" + service.getBalance(ctx.msisdn));
 * }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Screen {

    /**
     * The route path this screen handles. Must start with {@code /}.
     * Use {@code "/"} for the entry point (main menu).
     */
    String value();
}
