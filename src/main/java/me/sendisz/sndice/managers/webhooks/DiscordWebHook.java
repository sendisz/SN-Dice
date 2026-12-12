package me.sendisz.sndice.managers.webhooks;

import me.sendisz.sndice.SNDice;
import org.json.simple.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class DiscordWebHook {

    private final String webhookUrl;

    public DiscordWebHook(String webhookUrl) {
        if (webhookUrl == null || webhookUrl.isEmpty()) {
            throw new IllegalArgumentException("Webhook URL cannot be null or empty");
        }
        this.webhookUrl = webhookUrl;
    }

    public void sendMessage(String message) {
        try {
            if (webhookUrl == null || webhookUrl.isEmpty()) {
                SNDice.getPlugin().getLogger().info("WebHook URL IS NONE");
                throw new IllegalArgumentException("Webhook URL is null or empty");
            }

            URL url = new URL(webhookUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            JSONObject payload = new JSONObject();
            payload.put("content", message);

            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = payload.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
                os.flush();
            }

            int responseCode = connection.getResponseCode();

            if (responseCode != HttpURLConnection.HTTP_NO_CONTENT && responseCode != HttpURLConnection.HTTP_CREATED) {
                SNDice.getPlugin().getLogger().warning("Failed to send message: " + responseCode);
                return;
            }

            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
