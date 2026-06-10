package io.wolke.cardisk.model;

/**
 * Sealed marker interface for all valid return types from
 * {@link io.wolke.cardisk.annotation.Screen} handler methods.
 *
 * <p>Only the three framework-provided types are permitted:
 * <ul>
 *   <li>{@link Menu}</li>
 *   <li>{@link InputScreen}</li>
 *   <li>{@link EndScreen}</li>
 * </ul>
 */
public sealed interface UssdResult permits Menu, InputScreen, EndScreen {
}
