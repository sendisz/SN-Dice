package me.sendisz.sndice.files;

import me.sendisz.sndice.SNDice;
import me.sendisz.sndice.managers.region.RegionManager;
import me.sendisz.sndice.utils.YamlUpdater;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class LangFile {

    private static final SNDice plugin = SNDice.getPlugin();
    private static FileConfiguration langConfig;
    private static File langFile;

    public static void setup() {
        langFile = new File(plugin.getDataFolder(), "lang.yml");
        if (!langFile.exists()) {
            plugin.saveResource("lang.yml", false);
        }

        InputStream defaultLang = plugin.getResource("lang.yml");
        YamlUpdater.update(langFile, defaultLang, true);

        langConfig = YamlConfiguration.loadConfiguration(langFile);
    }

    public static String getString(String path) {
        String raw = langConfig.getString(path, path);
        return applyHexColors(ChatColor.translateAlternateColorCodes('&', raw));
    }

    public static List<String> getStringList(String path) {
        List<String> list = langConfig.getStringList(path);
        return list.stream()
                .map(s -> applyHexColors(ChatColor.translateAlternateColorCodes('&', s)))
                .collect(Collectors.toList());
    }

    public static void sendMessage(Player player, String path) {
        if (langConfig.isList(path)) {
            for (String line : getStringList(path)) {
                player.sendMessage(line);
            }
        } else {
            player.sendMessage(getString(path));
        }
    }

    public static void sendMessage(CommandSender sender, String path) {
        if (langConfig.isList(path)) {
            for (String line : getStringList(path)) {
                sender.sendMessage(line);
            }
        } else {
            sender.sendMessage(getString(path));
        }
    }

    public static void broadcast(Player p, String path, String clanName) {
        String message = getString(path);
        message = message.replace("%player%", p.getName());
        message = message.replace("%name%", clanName);
        Bukkit.broadcastMessage(message);
    }
    public static void sendFormattedMessage(Player player, String path, HashMap<String, String> placeholders) {
        if (langConfig.isList(path)) {
            for (String line : getStringList(path)) {
                player.sendMessage(applyPlaceholders(line, placeholders));
            }
        } else {
            String message = getString(path);
            player.sendMessage(applyPlaceholders(message, placeholders));
        }
    }
    public static void sendFormattedMessage(CommandSender sender, String path, HashMap<String, String> placeholders) {
        if (langConfig.isList(path)) {
            for (String line : getStringList(path)) {
                sender.sendMessage(applyPlaceholders(line, placeholders));
            }
        } else {
            String message = getString(path);
            sender.sendMessage(applyPlaceholders(message, placeholders));
        }
    }

    public static void sendActionBar(Player player, String path, HashMap<String, String> placeholders) {
        String raw = getString(path);
        String message = applyPlaceholders(raw, placeholders);
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(message));
    }

    public static void sendTitle(Player player, String titlePath, String subtitlePath, HashMap<String, String> placeholders, int fadeIn, int stay, int fadeOut) {
        String rawTitle = getString(titlePath);
        String rawSubtitle = getString(subtitlePath);

        String title = applyPlaceholders(rawTitle, placeholders);
        String subtitle = applyPlaceholders(rawSubtitle, placeholders);

        player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
    }
    public static void sendTitleFromSection(Player player, String section, HashMap<String, String> placeholders, int fadeIn, int stay, int fadeOut) {
        String titlePath = section + ".title";
        String subtitlePath = section + ".subtitle";
        sendTitle(player, titlePath, subtitlePath, placeholders, fadeIn, stay, fadeOut);
    }
    public static String getEconomyDisplayName() {
        String type = ConfigFile.getRawConfig().getString("economy_type", "NONE").toLowerCase();
        return langConfig.getString("economies." + type, type);
    }


    public static void broadcast(String path, HashMap<String, String> placeholders, Player... involved) {
        String type;
        switch(path.toLowerCase()){
            case "game.started" -> type = ConfigFile.getBroadcastStartType();
            case "game.ending" -> type = ConfigFile.getBroadcastEndType();
            default -> type = ConfigFile.getBroadcastDrawType();
        }

        List<Player> targets = new ArrayList<>();

        if (type.equalsIgnoreCase("ALL")) {
            targets.addAll(Bukkit.getOnlinePlayers());
        } else if (type.equalsIgnoreCase("ONLY_TO_BATTLERS")) {
            targets.addAll(List.of(involved));
        } else if (type.toUpperCase().startsWith("RADIUS_")) {
            try {
                int radius = Integer.parseInt(type.substring(7));
                Set<Player> nearby = new HashSet<>();
                for (Player p : involved) {
                    nearby.add(p); // always include the involved player
                    p.getNearbyEntities(radius, radius, radius).stream()
                            .filter(e -> e instanceof Player)
                            .map(e -> (Player) e)
                            .forEach(nearby::add);
                }
                targets.addAll(nearby);
            } catch (NumberFormatException e) {
                Bukkit.getLogger().warning("[SN-Dice] Invalid radius format: " + type);
                targets.addAll(List.of(involved)); // fallback
            }
        }else if (type.equalsIgnoreCase("REGION")) {
            if (RegionManager.isRegionEnabled()) {
                Bukkit.getOnlinePlayers().forEach(p -> {
                    if (RegionManager.isInsideRegion(p)) {
                        targets.add(p);
                    }
                });
            } else {
                targets.addAll(List.of(involved));
            }
        } else {
            //FALLBACK
            targets.addAll(List.of(involved));
        }

        for (Player player : targets) {
            sendFormattedMessage(player, path, placeholders);
        }
    }


    private static String applyPlaceholders(String message, HashMap<String, String> placeholders) {
        for (String key : placeholders.keySet()) {
            message = message.replace("%" + key + "%", placeholders.get(key));
        }
        return message;
    }
    public static String getDiscordMessage(String path, Map<String, String> placeholders) {
        String raw = langConfig.getString(path); // NO "discord_webhooks." prefix here
        if (raw == null) return null;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            raw = raw.replace("%" + entry.getKey() + "%", entry.getValue());
        }
        return raw;
    }

    public static List<String> getDiscordMessageList(String path, Map<String, String> placeholders) {
        List<String> rawList = langConfig.getStringList(path);
        if (rawList.isEmpty()) return null;
        List<String> parsed = new ArrayList<>();
        for (String line : rawList) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                line = line.replace("%" + entry.getKey() + "%", entry.getValue());
            }
            parsed.add(line);
        }
        return parsed;
    }

    public static String applyHexColors(String message) {
        String regex = "(?i)&?#([A-Fa-f0-9]{6})";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(regex);
        java.util.regex.Matcher matcher = pattern.matcher(message);
        StringBuilder buffer = new StringBuilder();

        while (matcher.find()) {
            String hex = matcher.group(1); // ✅ Works fine here
            StringBuilder replacement = new StringBuilder("§x");
            for (char c : hex.toCharArray()) {
                replacement.append('§').append(c);
            }
            matcher.appendReplacement(buffer, replacement.toString());
        }

        matcher.appendTail(buffer);
        return buffer.toString();
    }

}
