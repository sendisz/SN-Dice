package me.sendisz.sndice.economy;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class VaultEconomyProvider implements EconomyProvider {
    private final Economy vault;

    public VaultEconomyProvider(Economy vault) {
        this.vault = vault;
    }

    @Override
    public boolean hasEnough(Player player, double amount) {
        return vault.has(player, amount);
    }

    @Override
    public boolean withdraw(Player player, double amount) {
        return vault.withdrawPlayer(player, amount).transactionSuccess();
    }

    @Override
    public void deposit(Player player, double amount) {
        vault.depositPlayer(player, amount);
    }

    @Override
    public void returnBet(Player player, double amount) {
        deposit(player, amount);
    }

    @Override
    public String format(double amount) {
        return vault.format(amount);
    }
}
