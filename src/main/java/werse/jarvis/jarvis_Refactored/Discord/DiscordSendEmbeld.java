package werse.jarvis.jarvis_Refactored.Discord;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DiscordSendEmbeld {

    private final JavaPlugin plugin;

    public DiscordSendEmbeld(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void sendEmbeld(String type ,String message, int color, String user, String reportedUser, int timesOfReports, String webHookInfo) {
        //String webHookInfo = discordData.getdiscordWebHookURLBanedWorldsUpdate();

        if (webHookInfo == null || webHookInfo.isEmpty()) {
            plugin.getLogger().warning("webHookInfo nie został ustawiony w konfiguracji.");
            return;
        }
        String avatarUrl = "https://media.discordapp.net/attachments/929461062720446494/1317950323205214228/DALLE_2024-12-15_21.15.14_-_Create_a_512x512_ultra-modern_and_futuristic_logo_for_an_AI_bot_named_Jarvis._The_design_should_exude_power_and_innovation_with_glowing_neon_hues_of_.webp?ex=67608c63&is=675f3ae3&hm=616fd4a43ec75bd5b1181a844175efd42c8ac2b2607ffd90f26ec1bcb45f6540&=&format=webp&width=473&height=473"; // Upewnij się, że jest to bezpośredni link do obrazu
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String actualDate = now.format(dateFormatter);
        String actualTime = now.format(timeFormatter);

        // Tworzenie obiektu JSON za pomocą Gson
        JsonObject embed = new JsonObject();
        switch (type) {
            case "BlackListedWorld" -> {
                embed.addProperty("title", "Zaktualizowano bazę słów");
                embed.addProperty("description", String.format(
                        "**Data Aktualizacji:** %s\n" +
                                "**Godzina Aktualizacji:** %s\n" +
                                "**Dodane słowo** %s\n",
                        actualDate, actualTime, message
                ));
            }
            case "ReportedUser" ->{
                embed.addProperty("title", "Zgłoszenie gracza: " + user);
                embed.addProperty("description", String.format(
                        "**Godzina zgłoszenia:** %s\n" +
                                "**Data zgłoszenia:** %s\n" +
                                "**Gracz zgłaszający:** %s\n" +
                                "**Gracz zgłaszany:** %s\n" +
                                "**Liczba zgłoszeń:** %d\n" +
                                "**Powód:** %s",
                        actualTime, actualDate, user, reportedUser, timesOfReports, message
                ));
            }
            case "Muted" -> {
                embed.addProperty("title", "Wyciszono gracza: " + user);
                embed.addProperty("description", String.format(
                        "**Data zgłoszenia:** %s\n" +
                                "**Godzina zgłoszenia:** %s\n" +
                                "**Zgłoszony Gracz:** %s\n" +
                                "**Wiadomość gracza:** %s\n",
                        actualDate, actualTime, user, message
                ));
            }
            default -> {
                embed.addProperty("title", "Error!");
                embed.addProperty("description", String.format(
                        "**Coś poszło nie tak podczas wysyłania wiadomości!** %s\n" +
                                "**Zgłoś to do twórcy!** %s\n"
                ));
            }
        }

        embed.addProperty("color", color);

        JsonArray embeds = new JsonArray();
        embeds.add(embed);

        JsonObject payload = new JsonObject();
        payload.addProperty("username", "!Zgłoszenie!");
        payload.addProperty("avatar_url", avatarUrl);
        payload.add("embeds", embeds);

        // Wysyłanie żądania
        try {
            URL url = new URL(webHookInfo);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoOutput(true);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

            // Wysyłanie payloadu
            try (OutputStream outputStream = connection.getOutputStream()) {
                outputStream.write(payload.toString().getBytes("UTF-8"));
            }

            int responseCode = connection.getResponseCode();
            if (responseCode == 204) {
                plugin.getLogger().info("Wiadomość wysłana na Discorda pomyślnie.");
            } else {
                String responseMessage = new String(connection.getErrorStream().readAllBytes(), "UTF-8");
                plugin.getLogger().warning("Błąd podczas wysyłania wiadomości na Discorda. Kod odpowiedzi: " + responseCode);
                plugin.getLogger().warning("Treść błędu: " + responseMessage);
            }

            connection.disconnect();
        } catch (Exception e) {
            plugin.getLogger().severe("Wystąpił wyjątek podczas wysyłania webhooka: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
