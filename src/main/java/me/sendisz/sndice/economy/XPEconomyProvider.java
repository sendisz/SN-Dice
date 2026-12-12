package me.sendisz.sndice.economy;

import org.bukkit.entity.Player;

public class XPEconomyProvider implements EconomyProvider {
    @Override
    public boolean hasEnough(Player player, double amount) {
        return player.getLevel() >= (int) amount;
    }

    @Override
    public boolean withdraw(Player player, double amount) {
        if (!hasEnough(player, amount)) return false;
        player.setLevel(player.getLevel() - (int) amount);
        return true;
    }

    @Override
    public void deposit(Player player, double amount) {
        player.setLevel(player.getLevel() + (int) amount);
    }

    @Override
    public void returnBet(Player player, double amount) {
        deposit(player, amount);
    }

    @Override
    public String format(double amount) {
        return ((int) amount) + " XP Levels";
    }
}
