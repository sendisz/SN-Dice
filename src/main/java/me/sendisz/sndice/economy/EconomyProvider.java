package me.sendisz.sndice.economy;

import org.bukkit.entity.Player;

public interface EconomyProvider {
    boolean hasEnough(Player player, double amount);
    boolean withdraw(Player player, double amount);
    void deposit(Player player, double amount);
    void returnBet(Player player, double amount);
    String format(double amount);
}
