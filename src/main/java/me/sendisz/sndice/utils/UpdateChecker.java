package me.sendisz.sndice.utils;

import me.sendisz.sndice.SNDice;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class UpdateChecker {
    private final JavaPlugin plugin;
    private final String updateUrl;
    private String latestVersion = "unknown";
    private List<String> updateMessages = new ArrayList<>();
    private boolean updateAvailable = false;

    public UpdateChecker(JavaPlugin plugin, String updateUrl) {
        this.plugin = plugin;
        this.updateUrl = updateUrl;
    }

    public void checkForUpdates() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                URL url = new URL(updateUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);

                String currentVersion = plugin.getDescription().getVersion();
                List<String> messages = new ArrayList<>();
                String fetchedVersion = "unknown";

                try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                    String line;
                    boolean inUpdateMsgBlock = false;

                    while ((line = reader.readLine()) != null) {
                        line = line.trim();

                        if (line.startsWith("version:")) {
                            fetchedVersion = line.replace("version:", "").trim();
                        } else if (line.startsWith("update_msg:")) {
                            inUpdateMsgBlock = true;
                        } else if (inUpdateMsgBlock) {
                            if (line.startsWith("- ")) {
                                messages.add(line.substring(2).trim());
                            } else if (!line.isEmpty()) {
                                inUpdateMsgBlock = false; // End of update_msg block
                            }
                        }
                    }
                }

                this.latestVersion = fetchedVersion;
                this.updateMessages = messages;

                if (!currentVersion.equalsIgnoreCase(latestVersion)) {
                    updateAvailable = true;

                    updateMessages.replaceAll(msg ->
                            msg.replace("{version}", currentVersion)
                                    .replace("{new_version}", latestVersion)
                    );

                    updateMessages.forEach(msg ->
                            Bukkit.getConsoleSender().sendMessage(ChatColor.translateAlternateColorCodes('&', msg))
                    );
                }

            } catch (Exception e) {
                plugin.getLogger().warning("[SN-Dice] Failed to check for updates.");
                e.printStackTrace();
            }
        });
    }

    public boolean isUpdateAvailable() {
        return updateAvailable;
    }

    public List<String> getUpdateMessages() {
        return updateMessages;
    }

    public String getLatestVersion() {
        return latestVersion;
    }
}
