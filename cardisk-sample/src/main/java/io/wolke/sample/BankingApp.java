package io.wolke.sample;

import io.wolke.cardisk.annotation.Cardisk;
import io.wolke.cardisk.annotation.Screen;
import io.wolke.cardisk.model.Menu;
import jakarta.enterprise.context.ApplicationScoped;

@Cardisk
@ApplicationScoped
public class BankingApp {

    @Screen("/")
    public Menu home() {
        return Menu.of("Wolke Banking")
                .option("Check Balance", "/balance")
                .option("Transfer Money", "/transfer");
    }
}