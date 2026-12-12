package me.sendisz.sndice;

import me.sendisz.sndice.commands.DiceCommand;
import me.sendisz.sndice.files.ConfigFile;
import me.sendisz.sndice.files.LangFile;
import me.sendisz.sndice.listeners.DiceInventoryListener;
import me.sendisz.sndice.listeners.JoinListener;
import me.sendisz.sndice.managers.alias.CommandAlias;
import me.sendisz.sndice.managers.dice.DiceManager;
import me.sendisz.sndice.managers.economy.EconomyManager;
import me.sendisz.sndice.managers.logs.LogsManager;
import me.sendisz.sndice.managers.numbers.NumbersManager;
import me.sendisz.sndice.managers.region.RegionManager;
import me.sendisz.sndice.placeholders.Placeholder;
import me.sendisz.sndice.utils.UpdateChecker;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Field;
import java.util.List;

public final class SNDice extends JavaPlugin {

    private DiceHandler diceHandler;
    private static SNDice plugin;
    private static Economy vaultEconomy;

    @Override
    public void onEnable() {
        plugin = this;
        saveDefaultConfig();
        LangFile.setup();
        ConfigFile.load();

        String economyHook = setupEconomyFallback();
        EconomyManager.load();

        RegionManager.loadFromConfig();
        NumbersManager.load();
        LogsManager.init();

        String bukkitVersion = Bukkit.getBukkitVersion();
        String mcVersion = bukkitVersion.split("-")[0];

        UpdateChecker updateChecker = new UpdateChecker(this, "https://raw.githubusercontent.com/sendisz/latest-version.txt/refs/heads/main/SN-Dice");
        if (ConfigFile.isUpdateCheckerConsole()) updateChecker.checkForUpdates();

        setupVault();
        boolean placeholderHook = false;
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null){
            placeholderHook = true;
            new Placeholder().register();
        }

        if (mcVersion.startsWith("1.19")) {
            diceHandler = new me.sendisz.sndice.version.v1_19_R3.DiceHandlerImpl();
        } else if (mcVersion.startsWith("1.20")) {
            diceHandler = new me.sendisz.sndice.version.v1_20_R1.DiceHandlerImpl();
        } else if (mcVersion.startsWith("1.21")) {
            diceHandler = new me.sendisz.sndice.version.v1_21_R1.DiceHandlerImpl();
        } else {
            getLogger().warning("Unsupported Minecraft version: " + mcVersion + ". Plugin disabled.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getCommand("dice").setExecutor(new DiceCommand());
        CommandAlias.register(ConfigFile.getRawConfig().getStringList("command_aliases"), "dice");

        loadMessage(economyHook, mcVersion, placeholderHook, updateChecker, ConfigFile.getRawConfig().getStringList("command_aliases"));

        getServer().getPluginManager().registerEvents(new DiceInventoryListener(), this);
        getServer().getPluginManager().registerEvents(new JoinListener(updateChecker), this);
    }


    @Override
    public void onDisable(){
        DiceManager.clearAllOffers();
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null){
            new Placeholder().unregister();
        }
    }

    public static SNDice getPlugin() {
        return plugin;
    }

    private void loadMessage(String economyHook, String mcVersion, boolean placeholderHook, UpdateChecker updateChecker,
                             List<String> aliases){
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            Bukkit.getConsoleSender().sendMessage("");
            Bukkit.getConsoleSender().sendMessage(ChatColor.translateAlternateColorCodes('&', "&7[&6SN-DICE&7] &7One &eof the best&7 dice plugins!"));
            Bukkit.getConsoleSender().sendMessage(ChatColor.translateAlternateColorCodes('&', "     &8> &7Server version: &a"+mcVersion));
            Bukkit.getConsoleSender().sendMessage(ChatColor.translateAlternateColorCodes('&', "     &8> &7Economy hook: &a"+economyHook));
            Bukkit.getConsoleSender().sendMessage(ChatColor.translateAlternateColorCodes('&', "     &8> &7PlaceholderAPI: &a"+(placeholderHook ? "hooked" : "not found")));
            Bukkit.getConsoleSender().sendMessage(ChatColor.translateAlternateColorCodes('&', "     &8> &7Loaded aliases: &a"+String.join(", ", aliases)));

            Bukkit.getConsoleSender().sendMessage(ChatColor.translateAlternateColorCodes('&', "     &8> &7Your &eusing SN-Dice&7 version: &a"+getDescription().getVersion()));
            //Bukkit.getConsoleSender().sendMessage(ChatColor.translateAlternateColorCodes('&', "     &8> &eLatest SN-Dice&7 version: &a"+updateChecker.getLatestVersion()));
            Bukkit.getConsoleSender().sendMessage("");
        });
    }

    private String setupEconomyFallback() {
        String economyType = ConfigFile.getRawConfig().getString("economy_type", "NONE").toUpperCase();

        switch (economyType) {
            case "VAULT":
                if (getServer().getPluginManager().getPlugin("Vault") != null) {
                    if (setupVault()) {
                        return "VAULT";
                    } else {
                        fallbackToNone("Vault was found but economy provider is missing.");
                    }
                } else {
                    fallbackToNone("Vault not found. Falling back to NONE.");
                }
                break;

            case "XP":
                return "XP";

            case "NONE":
            default:
                return "NONE";
        }
        return "NONE";
    }

    private void fallbackToNone(String reason) {
        Bukkit.getLogger().warning("[SNDice] " + reason);
        ConfigFile.getRawConfig().set("economy_type", "NONE");
        Bukkit.getLogger().info("[SNDice] Economy type forced to NONE.");
    }

    private boolean setupVault() {
        try {
            RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
            if (rsp != null) {
                EconomyManager.setVaultEconomy(rsp.getProvider());
                return true;
            }
        } catch (NoClassDefFoundError e) {
            return false;
        }
        return false;
    }


    public static Economy getVaultEconomy() {
        return vaultEconomy;
    }

}

