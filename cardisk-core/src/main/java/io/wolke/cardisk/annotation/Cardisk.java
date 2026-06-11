package io.wolke.cardisk.annotation;

import io.quarkus.arc.Unremovable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Stereotype;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class as a Cardisk USSD application.
 *
 * <p>Any class annotated with {@code @Cardisk} is automatically discovered
 * by the framework engine. Methods within it can be annotated with
 * {@link Screen} to define route handlers.
 *
 * <p>The class is automatically a CDI {@code @ApplicationScoped} bean,
 * so standard {@code @Inject} works normally inside it.
 *
 * <pre>{@code
 * @Cardisk
 * public class BankingApp {
 *
 *     @Inject
 *     AccountService accounts;
 *
 *     @Screen("/")
 *     public Menu home() {
 *         return Menu.of("Welcome")
 *             .option("Balance",  "/balance")
 *             .option("Transfer", "/transfer");
 *     }
 * }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Stereotype
@ApplicationScoped
@Unremovable
public @interface Cardisk {
}