package me.sendisz.sndice.files;

import me.sendisz.sndice.SNDice;
import me.sendisz.sndice.managers.numbers.NumbersManager;
import me.sendisz.sndice.managers.region.RegionManager;
import me.sendisz.sndice.utils.YamlUpdater;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ConfigFile {

    private static FileConfiguration config;

    // Cached values
    private static boolean updateCheckerConsole;
    private static boolean updateCheckerInGame;
    private static double minBet;
    private static double maxBet;
    private static int timeToAccept;
    private static String offerType;
    private static String timeRunningOutType;
    private static int cooldown;
    private static String cooldownBypassPermission;
    private static List<CooldownPermission> customCooldownPermissions = Collections.emptyList();
    private static int maxIncomingOffers;
    private static boolean smartAmountsEnabled;
    private static boolean smartAmountsCaseSensitive;
    private static int smartAmountsMaxDecimalPlaces;
    private static Map<String, BigDecimal> smartAmountSuffixes = Collections.emptyMap();
    private static String broadcastStart;
    private static String broadcastEnd;
    private static String broadcastDraw;
    private static int rollingTime;
    private static int numberChanging;
    private static double tax;
    private static int closeInvTicks;
    private static String economyType;
    private static String dateFormat;
    private static String timeZone;
    private static boolean logOffAutoLose;
    private static String logWebhook, announceWebhook;

    public static void load() {
        SNDice plugin = SNDice.getPlugin();

        // Safely update config.yml
        File configFile = new File(plugin.getDataFolder(), "config.yml");
        InputStream defaultConfig = plugin.getResource("config.yml");
        YamlUpdater.update(configFile, defaultConfig, false);

        plugin.reloadConfig();
        config = plugin.getConfig();

        // Read config values
        updateCheckerConsole = config.getBoolean("update_checker.console", true);
        updateCheckerInGame = config.getBoolean("update_checker.in_game", true);
        minBet = config.getDouble("options.min_bet", 100.0);
        maxBet = config.getDouble("options.max_bet", 10000.0);
        timeToAccept = config.getInt("options.time_to_accept", 10);
        offerType = config.getString("offer");
        timeRunningOutType = config.getString("time_running_out");
        cooldown = config.getInt("options.cooldown", 30);
        cooldownBypassPermission = config.getString("cooldowns.bypass_permission", "");
        customCooldownPermissions = loadCustomCooldownPermissions(config);
        maxIncomingOffers = Math.max(0, config.getInt("offer_settings.max_incoming", 0));
        smartAmountsEnabled = config.getBoolean("smart_amounts.enabled", true);
        smartAmountsCaseSensitive = config.getBoolean("smart_amounts.case_sensitive", false);
        smartAmountsMaxDecimalPlaces = Math.max(0, config.getInt("smart_amounts.max_decimal_places", 2));
        smartAmountSuffixes = loadSmartAmountSuffixes(config);
        broadcastStart = config.getString("broadcast.game_start", "ALL");
        broadcastEnd = config.getString("broadcast.game_end", "ALL");
        broadcastDraw = config.getString("broadcast.game_draw", "ALL");
        rollingTime = config.getInt("rolling.time", 5);
        numberChanging = config.getInt("rolling.number_changing", 10);
        tax = config.getDouble("options.tax", 0.0);
        closeInvTicks = config.getInt("rolling.close_gui", 20);
        economyType = config.getString("economy_type", "XP");
        timeZone = config.getString("date.timezone", "Europe/Vilnius");
        dateFormat = config.getString("date.format", "uuuu-MM-dd HH:mm");
        logOffAutoLose = config.getBoolean("options.log_off_auto_lose", true);
        logWebhook = ConfigFile.getRawConfig().getString("discord_webhook.log_events", "");
        announceWebhook = ConfigFile.getRawConfig().getString("discord_webhook.game_announcements", "");

    }

    public static boolean isUpdateCheckerConsole() { return updateCheckerConsole; }
    public static boolean isUpdateCheckerInGame() {return updateCheckerInGame;}
    public static double getMinBet() { return minBet; }
    public static double getMaxBet() { return maxBet; }
    public static int getTimeToAccept() { return timeToAccept; }
    public static String getOfferType() {return offerType;}
    public static String getTimeRunningOutType() {return timeRunningOutType;}
    public static int getCooldown() {return cooldown;}
    public static int getCooldown(Player player) {
        if (hasPermission(player, cooldownBypassPermission)) return 0;

        int resolvedCooldown = Math.max(0, cooldown);
        for (CooldownPermission customCooldown : customCooldownPermissions) {
            if (hasPermission(player, customCooldown.permission())) {
                resolvedCooldown = Math.min(resolvedCooldown, customCooldown.seconds());
            }
        }
        return resolvedCooldown;
    }
    public static boolean isCooldownBypassed(Player player) {
        return hasPermission(player, cooldownBypassPermission);
    }
    public static int getMaxIncomingOffers() {return maxIncomingOffers;}
    public static boolean areSmartAmountsEnabled() {return smartAmountsEnabled;}
    public static boolean areSmartAmountsCaseSensitive() {return smartAmountsCaseSensitive;}
    public static int getSmartAmountsMaxDecimalPlaces() {return smartAmountsMaxDecimalPlaces;}
    public static Map<String, BigDecimal> getSmartAmountSuffixes() {return smartAmountSuffixes;}
    public static String getBroadcastStartType() { return broadcastStart; }
    public static String getBroadcastEndType() { return broadcastEnd; }
    public static String getBroadcastDrawType() {return broadcastDraw;}
    public static int getNumberChanging() {return numberChanging;}
    public static int getRollingTime() {return rollingTime;}
    public static double getTax() {return tax;}
    public static int getCloseInvTicks() {return closeInvTicks;}
    public static boolean isLoggingEnabled() {return config.getBoolean("logs.enabled", false);}
    public static boolean shouldLogOffers() {return config.getBoolean("logs.log_offers", false);}
    public static boolean shouldLogGames() {return config.getBoolean("logs.log_games", false);}
    public static int getLogRetentionDays() {return config.getInt("logs.delete_logs_after", 7);}
    public static String getEconomyType() {return economyType.toLowerCase();}
    public static String getTimeZone() {return timeZone;}
    public static String getDateFormat() {return dateFormat;}
    public static boolean isLogOffAutoLose() {return logOffAutoLose;}
    public static String getAnnounceWebhook() {return announceWebhook;}
    public static String getLogWebhook() {return logWebhook;}

    public static void reload() {
        load();
        RegionManager.loadFromConfig();
        NumbersManager.load();
    }

    public static FileConfiguration getRawConfig() {
        return config;
    }

    private static List<CooldownPermission> loadCustomCooldownPermissions(FileConfiguration source) {
        List<CooldownPermission> permissions = new ArrayList<>();
        for (Map<?, ?> entry : source.getMapList("cooldowns.custom_permissions")) {
            Object permissionValue = entry.get("permission");
            Object cooldownValue = entry.get("cooldown");
            if (!(permissionValue instanceof String permission) || permission.isBlank() || cooldownValue == null) {
                continue;
            }

            try {
                int seconds = Math.max(0, Integer.parseInt(String.valueOf(cooldownValue)));
                permissions.add(new CooldownPermission(permission, seconds));
            } catch (NumberFormatException ignored) {
                SNDice.getPlugin().getLogger().warning("Invalid cooldown for permission '" + permission + "'.");
            }
        }
        return List.copyOf(permissions);
    }

    private static Map<String, BigDecimal> loadSmartAmountSuffixes(FileConfiguration source) {
        ConfigurationSection section = source.getConfigurationSection("smart_amounts.suffixes");
        if (section == null) return Collections.emptyMap();

        Map<String, BigDecimal> suffixes = new LinkedHashMap<>();
        for (String suffix : section.getKeys(false)) {
            if (suffix.isBlank()) continue;
            try {
                BigDecimal multiplier = new BigDecimal(String.valueOf(section.get(suffix)));
                if (multiplier.signum() > 0) {
                    suffixes.put(suffix, multiplier);
                }
            } catch (NumberFormatException ignored) {
                SNDice.getPlugin().getLogger().warning("Invalid smart amount multiplier for suffix '" + suffix + "'.");
            }
        }
        return Collections.unmodifiableMap(suffixes);
    }

    private static boolean hasPermission(Player player, String permission) {
        return permission != null && !permission.isBlank() && player.hasPermission(permission);
    }

    private record CooldownPermission(String permission, int seconds) {}
}
