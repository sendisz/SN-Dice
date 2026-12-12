package me.sendisz.sndice.managers.stats;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class PlayerStats {
    private final UUID uuid;
    private final File file;
    private final YamlConfiguration config;

    public PlayerStats(UUID uuid) {
        this.uuid = uuid;
        this.file = new File(Bukkit.getPluginManager().getPlugin("SN-Dice").getDataFolder(), "playerdata/" + uuid + ".yml");
        if (!file.exists()) {
            try {
                file.getParentFile().mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        this.config = YamlConfiguration.loadConfiguration(file);
        loadDefaults();
    }

    private void loadDefaults() {
        if (!config.contains("games_played")) config.set("games_played", 0);
        if (!config.contains("games_won")) config.set("games_won", 0);
        if (!config.contains("profit")) config.set("profit", 0.0);
        if (!config.contains("last_played")) config.set("last_played", "Never");
        if (!config.contains("blacklisted")) config.set("blacklisted", false);
        if (Bukkit.getOfflinePlayer(uuid).getName() != null)
            if (!config.contains("player")) config.set("player", Bukkit.getOfflinePlayer(uuid).getName());
        save();
    }

    public void incrementGamesPlayed() {
        config.set("games_played", config.getInt("games_played") + 1);
        save();
    }

    public void incrementGamesWon() {
        config.set("games_won", config.getInt("games_won") + 1);
        save();
    }

    public void addProfit(double amount) {
        config.set("profit", config.getDouble("profit") + amount);
        save();
    }

    public void setLastPlayed(String timestamp) {
        config.set("last_played", timestamp);
        save();
    }

    public boolean isBlacklisted() {
        return config.getBoolean("blacklisted", false);
    }

    public void setBlacklisted(boolean value) {
        config.set("blacklisted", value);
        save();
    }

    public int getGamesPlayed() { return config.getInt("games_played"); }
    public int getGamesWon() { return config.getInt("games_won"); }
    public double getProfit() { return config.getDouble("profit"); }
    public String getLastPlayed() { return config.getString("last_played"); }

    public void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void reset(){
        config.set("games_played", 0);
        config.set("games_won", 0);
        config.set("profit", 0.0);
        config.set("last_played", "Never");
        config.set("blacklisted", false);
        save();
    }
}
