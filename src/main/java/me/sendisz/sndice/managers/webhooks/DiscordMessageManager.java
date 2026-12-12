package me.sendisz.sndice.managers.webhooks;

import me.sendisz.sndice.files.ConfigFile;
import me.sendisz.sndice.files.LangFile;
import org.bukkit.Bukkit;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DiscordMessageManager {

    public enum WebhookType {
        LOG_EVENTS("discord_webhook.log_events"),
        GAME_ANNOUNCEMENTS("discord_webhook.game_announcements");

        private final String configPath;
        WebhookType(String configPath) {
            this.configPath = configPath;
        }

        public String getUrlFromConfig() {
            return ConfigFile.getRawConfig().getString(this.configPath, "");
        }
    }

    public static void send(WebhookType type, String messagePath, Map<String, String> placeholders) {
        String url = type.getUrlFromConfig();
        if (url == null || url.isEmpty()) return;

        String message = LangFile.getDiscordMessage(messagePath, placeholders);
        if (message != null && !message.isEmpty()) {
            new DiscordWebHook(url).sendMessage(message);
        }
    }

    public static void sendMultiline(WebhookType type, String messageListPath, Map<String, String> placeholders) {
        String url = type.getUrlFromConfig();
        if (url == null || url.isEmpty()) return;

        List<String> lines = LangFile.getDiscordMessageList(messageListPath, placeholders);
        if (lines != null && !lines.isEmpty()) {
            new DiscordWebHook(url).sendMessage(String.join("\n", lines));
        }
    }
}
