package io.wolke.sample;

import io.wolke.cardisk.annotation.Cardisk;
import io.wolke.cardisk.annotation.Screen;
import io.wolke.cardisk.context.CardiskContext;
import io.wolke.cardisk.model.EndScreen;
import io.wolke.cardisk.model.InputScreen;
import io.wolke.cardisk.model.Menu;
import jakarta.inject.Inject;

/**
 * Sample banking USSD application built with Cardisk.
 *
 * This is the ENTIRE application. No JAX-RS, no XML, no routing config —
 * just annotated methods returning typed objects.
 *
 * Session flow:
 *
 *  /  ──────────────┬──► /balance              → EndScreen
 *                   ├──► /transfer             → InputScreen (recipient)
 *                   │       └─ /transfer/amount → InputScreen (amount)
 *                   │               └─ /transfer/confirm → EndScreen
 *                   ├──► /savings              → Menu
 *                   │       ├─ /savings/balance → EndScreen
 *                   │       └─ /savings/deposit → InputScreen
 *                   │               └─ /savings/deposit/confirm → EndScreen
 *                   └──► /about               → EndScreen
 */
@Cardisk
public class BankingApp {

    @Inject
    AccountService accounts;

    // -------------------------------------------------------------------------
    // Main menu
    // -------------------------------------------------------------------------

    @Screen("/")
    public Menu home() {
        return Menu.of("Wolke Banking")
            .option("Check Balance",  "/balance")
            .option("Transfer Money", "/transfer")
            .option("Savings",        "/savings")
            .option("About",          "/about");
    }

    // -------------------------------------------------------------------------
    // Balance
    // -------------------------------------------------------------------------

    @Screen("/balance")
    public EndScreen balance(CardiskContext ctx) {
        return EndScreen.of(String.format(
            "Account Balance\nMSISDN: %s\nBalance: MZN %.2f",
            ctx.msisdn, accounts.getBalance(ctx.msisdn)
        ));
    }

    // -------------------------------------------------------------------------
    // Transfer — multi-step form
    // -------------------------------------------------------------------------

    @Screen("/transfer")
    public InputScreen transfer() {
        return InputScreen.of("Enter recipient phone number:", "/transfer/amount");
    }

    @Screen("/transfer/amount")
    public InputScreen transferAmount(CardiskContext ctx) {
        ctx.session.put("transfer_to", ctx.input);
        return InputScreen.of("Enter amount to transfer (MZN):", "/transfer/confirm");
    }

    @Screen("/transfer/confirm")
    public EndScreen transferConfirm(CardiskContext ctx) {
        String recipient = ctx.session.get("transfer_to");
        double amount;
        try {
            amount = Double.parseDouble(ctx.input.trim());
        } catch (NumberFormatException e) {
            return EndScreen.of("Invalid amount. Transfer cancelled.");
        }

        boolean ok = accounts.transfer(ctx.msisdn, recipient, amount);
        if (!ok) {
            return EndScreen.of("Insufficient funds. Transfer failed.");
        }
        return EndScreen.of(String.format(
            "Transfer successful!\nTo: %s\nAmount: MZN %.2f\nNew balance: MZN %.2f",
            recipient, amount, accounts.getBalance(ctx.msisdn)
        ));
    }

    // -------------------------------------------------------------------------
    // Savings sub-menu
    // -------------------------------------------------------------------------

    @Screen("/savings")
    public Menu savings() {
        return Menu.of("Savings Account")
            .option("Check Savings Balance", "/savings/balance")
            .option("Deposit to Savings",    "/savings/deposit")
            .option("Back to Main Menu",     "/");
    }

    @Screen("/savings/balance")
    public EndScreen savingsBalance(CardiskContext ctx) {
        return EndScreen.of(String.format(
            "Savings Balance\nMZN %.2f", accounts.getSavingsBalance(ctx.msisdn)
        ));
    }

    @Screen("/savings/deposit")
    public InputScreen savingsDeposit() {
        return InputScreen.of("Enter deposit amount (MZN):", "/savings/deposit/confirm");
    }

    @Screen("/savings/deposit/confirm")
    public EndScreen savingsDepositConfirm(CardiskContext ctx) {
        double amount;
        try {
            amount = Double.parseDouble(ctx.input.trim());
        } catch (NumberFormatException e) {
            return EndScreen.of("Invalid amount. Deposit cancelled.");
        }
        accounts.depositSavings(ctx.msisdn, amount);
        return EndScreen.of(String.format(
            "Deposit successful!\nAmount: MZN %.2f\nNew savings: MZN %.2f",
            amount, accounts.getSavingsBalance(ctx.msisdn)
        ));
    }

    // -------------------------------------------------------------------------
    // About
    // -------------------------------------------------------------------------

    @Screen("/about")
    public EndScreen about() {
        return EndScreen.of("Wolke Banking v1.0\nPowered by Cardisk\ncardisk.wolke.host");
    }
}
