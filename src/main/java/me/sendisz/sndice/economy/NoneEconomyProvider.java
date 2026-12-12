package me.sendisz.sndice.economy;

import org.bukkit.entity.Player;

public class NoneEconomyProvider implements EconomyProvider {
    @Override
    public boolean hasEnough(Player player, double amount) {
        return true;
    }

    @Override
    public boolean withdraw(Player player, double amount) {
        return true;
    }

    @Override
    public void deposit(Player player, double amount) {
    }

    @Override
    public void returnBet(Player player, double amount) {
    }

    @Override
    public String format(double amount) {
        return "";
    }
}
