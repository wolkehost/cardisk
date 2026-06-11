package io.wolke.sample;

import jakarta.enterprise.context.ApplicationScoped;
import io.wolke.cardisk.annotation.Cardisk;
import io.wolke.cardisk.annotation.Screen;
import io.wolke.cardisk.model.Menu;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mock account service — replace with your real data layer.
 */
@ApplicationScoped
public class AccountService {

    private final Map<String, Double> balances = new ConcurrentHashMap<>(Map.of(
        "258840000001", 1500.00,
        "258840000002",  320.50,
        "258840000003", 9999.99
    ));

    private final Map<String, Double> savings = new ConcurrentHashMap<>(Map.of(
        "258840000001", 5000.00,
        "258840000002", 1200.00
    ));

    public double getBalance(String msisdn) {
        return balances.getOrDefault(msisdn, 0.00);
    }

    public double getSavingsBalance(String msisdn) {
        return savings.getOrDefault(msisdn, 0.00);
    }

    public boolean transfer(String from, String to, double amount) {
        double current = balances.getOrDefault(from, 0.00);
        if (current < amount) return false;
        balances.put(from, current - amount);
        balances.merge(to, amount, Double::sum);
        return true;
    }

    public void depositSavings(String msisdn, double amount) {
        savings.merge(msisdn, amount, Double::sum);
    }
}
