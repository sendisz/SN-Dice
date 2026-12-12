package me.sendisz.sndice.utils;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class YamlUpdater {

    public static void update(File fileOnDisk, InputStream defaultFileStream, boolean isLangFile) {
        if (defaultFileStream == null) return;

        FileConfiguration currentConfig = YamlConfiguration.loadConfiguration(fileOnDisk);
        FileConfiguration defaultConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(defaultFileStream, StandardCharsets.UTF_8));

        boolean changed = false;
        Set<String> keys = defaultConfig.getKeys(true);

        for (String key : keys) {
            if (!currentConfig.contains(key)) {
                currentConfig.set(key, defaultConfig.get(key));
                changed = true;
            }
        }

        if (changed) {
            try {
                currentConfig.save(fileOnDisk);

                List<String> lines = Files.readAllLines(fileOnDisk.toPath());
                List<String> updatedLines = new ArrayList<>();

                for (int i = 0; i < lines.size(); i++) {
                    String line = lines.get(i);

                    if (!isLangFile && line.trim().startsWith("discord_webhook:")) {
                        updatedLines.add("");
                        updatedLines.add("# WebHooks");
                        updatedLines.add("# Provide a full Discord webhook URL to enable logging and announcements.");
                        updatedLines.add("# Leave the value empty (\"\") to disable a specific webhook.");
                        updatedLines.add("# You can customize the webhook messages inside `lang.yml`.");
                    }

                    if (isLangFile && line.trim().startsWith("discord_webhooks:")) {
                        if (i > 0 && !lines.get(i - 1).isEmpty()) {
                            updatedLines.add("");
                        }
                    }

                    updatedLines.add(line);

//                    if (isLangFile && line.trim().matches("^[a-zA-Z0-9_]+:.*")) {
//                        if ((i + 1 < lines.size()) && !lines.get(i + 1).trim().startsWith("-")) {
//                            updatedLines.add("");
//                        }
//                    }
                }
                Files.write(fileOnDisk.toPath(), updatedLines);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

}
