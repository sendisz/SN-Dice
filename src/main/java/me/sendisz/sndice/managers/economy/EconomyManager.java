package me.sendisz.sndice.managers.economy;

import me.sendisz.sndice.economy.*;
import me.sendisz.sndice.files.ConfigFile;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;

public class EconomyManager {

    private static EconomyProvider provider;

    public static void load() {
        String type = ConfigFile.getRawConfig().getString("economy_type", "NONE").toUpperCase();
        switch (type) {
            case "VAULT" -> {
                if (Bukkit.getPluginManager().getPlugin("Vault") != null && vaultEconomy != null) {
                    provider = new VaultEconomyProvider(vaultEconomy);
                } else {
                    Bukkit.getLogger().warning("[SNDice] Vault not found or not hooked! Using NONE economy.");
                    provider = new NoneEconomyProvider();
                }
            }
            case "XP" -> provider = new XPEconomyProvider();
            default -> provider = new NoneEconomyProvider();
        }
    }

    private static Economy vaultEconomy;

    public static void setVaultEconomy(Economy economy) {
        vaultEconomy = economy;
    }

    public static EconomyProvider get() {
        return provider;
    }
}
