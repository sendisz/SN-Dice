package me.sendisz.sndice.managers.logs;

import me.sendisz.sndice.SNDice;
import me.sendisz.sndice.files.ConfigFile;
import me.sendisz.sndice.utils.TimeUtil;
import org.bukkit.Bukkit;

import java.io.*;
import java.nio.file.Files;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Objects;

public class LogsManager {

    private static final File logsDir = new File(SNDice.getPlugin().getDataFolder(), "logs");

    public static void init() {
        if (!ConfigFile.isLoggingEnabled()) return;
        if (!logsDir.exists()) logsDir.mkdirs();
        cleanupOldLogs();
    }

    public static void logOffer(String message) {
        if (ConfigFile.shouldLogOffers()) log("OFFER", message);
    }

    public static void logGame(String message) {
        if (ConfigFile.shouldLogGames()) log("GAME", message);
    }

    private static void log(String type, String message) {
        if (!ConfigFile.isLoggingEnabled()) return;

        String fileDate = getFormattedDateOnly(); // e.g., 2025-07-26
        File logFile = new File(logsDir, fileDate + ".yml");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
            String timestamp = TimeUtil.getFormattedNow();
            writer.write("[" + type + "] [" + timestamp + "] " + message);
            writer.newLine();
        } catch (IOException e) {
            Bukkit.getLogger().warning("[SNDice] Failed to write log: " + e.getMessage());
        }
    }

    private static void cleanupOldLogs() {
        int days = ConfigFile.getLogRetentionDays();
        if (days <= 0) return;

        File[] files = logsDir.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;

        ZoneId zoneId = ZoneId.of(ConfigFile.getTimeZone());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd");

        ZonedDateTime cutoffTime = ZonedDateTime.now(zoneId).minusDays(days);

        for (File file : files) {
            String fileName = file.getName().replace(".yml", "");
            try {
                ZonedDateTime fileDate = ZonedDateTime.parse(fileName + "T00:00:00" + zoneId.getRules().getOffset(Instant.from(cutoffTime)).getId(),
                        DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ssXXXXX").withZone(zoneId));
                if (fileDate.isBefore(cutoffTime)) {
                    Files.delete(file.toPath());
                    Bukkit.getLogger().info("[SNDice] Deleted old log file: " + file.getName());
                }
            } catch (Exception ignored) {

            }
        }
    }

    private static String getFormattedDateOnly() {
        String format = ConfigFile.getDateFormat();
        String dateOnlyFormat = format.split(" ")[0];
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of(ConfigFile.getTimeZone()));
        return now.format(DateTimeFormatter.ofPattern(dateOnlyFormat));
    }
}
