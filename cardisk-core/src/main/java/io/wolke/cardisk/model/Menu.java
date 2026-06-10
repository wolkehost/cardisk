package io.wolke.cardisk.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A USSD screen that displays a numbered list of options.
 *
 * <p>The framework automatically numbers options (1, 2, 3…) and
 * navigates to the correct route when the user types a number.
 *
 * <pre>{@code
 * @Screen("/")
 * public Menu home() {
 *     return Menu.of("Main Menu")
 *         .option("Balance",  "/balance")
 *         .option("Transfer", "/transfer")
 *         .option("Settings", "/settings");
 * }
 * }</pre>
 *
 * Output sent to the handset:
 * <pre>
 * Main Menu
 * 1. Balance
 * 2. Transfer
 * 3. Settings
 * </pre>
 */
public final class Menu implements UssdResult {

    private final String title;
    private final List<MenuOption> options = new ArrayList<>();

    private Menu(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Menu title must not be blank");
        }
        this.title = title;
    }

    /** Creates a new Menu with the given title. */
    public static Menu of(String title) {
        return new Menu(title);
    }

    /**
     * Adds a numbered option.
     *
     * @param label display text shown to the user
     * @param route route path to navigate to when selected
     */
    public Menu option(String label, String route) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Option label must not be blank");
        }
        if (route == null || !route.startsWith("/")) {
            throw new IllegalArgumentException("Route must start with '/': " + route);
        }
        options.add(new MenuOption(label, route));
        return this;
    }

    public String getTitle() { return title; }

    public List<MenuOption> getOptions() {
        return Collections.unmodifiableList(options);
    }

    /** Builds the display string sent to the handset. */
    public String render() {
        StringBuilder sb = new StringBuilder(title).append("\n");
        for (int i = 0; i < options.size(); i++) {
            sb.append(i + 1).append(". ").append(options.get(i).label()).append("\n");
        }
        return sb.toString().stripTrailing();
    }

    /** A single menu option. */
    public record MenuOption(String label, String route) {}
}
