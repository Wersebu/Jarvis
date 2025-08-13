package werse.jarvis.jarvis_Refactored.AICode;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import werse.jarvis.jarvis_Refactored.AICode.Thread.Thread;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class CheckTimings implements Listener {
    private final JavaPlugin plugin;
    private final AIConnect aiConnect;
    private final String PREFIX;
    private boolean isEnabled;
    private String Type;
    private double TPS_CONFIG;

    public CheckTimings(JavaPlugin plugin) {
        this.plugin = plugin;
        this.aiConnect = new AIConnect(plugin);
        this.PREFIX = aiConnect.PREFIX_NEW();
        Bukkit.getPluginManager().registerEvents(this, plugin);
        this.isEnabled = plugin.getConfig().getBoolean("general.ai_check_timings.enabled");
        this.Type = plugin.getConfig().getString("general.ai_check_timings.type");
        this.TPS_CONFIG = plugin.getConfig().getDouble("general.ai_check_timings.tps_lower_then");

    }
    public void monitorTPSAndAnalyze() {
        new BukkitRunnable() {
            @Override
            public void run() {
                double tps = getTPS();
                if (isEnabled) {
                    if (tps <= TPS_CONFIG) {
                        if (Type.equals("timings")) {
                            startTimingsAnalysis();
                        } else if (Type.equals("spark")) {
                            startSparkAnalysis();
                        } else {
                            Bukkit.getLogger().info("[Jarvis] Wrong type in general.ai_check_timings.type avalibe types are 'timings' or 'spark'");
                        }
                    }
                    this.cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 100L);
    }

    private void startTimingsAnalysis() {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "timings on");
        sendMessageToConsoleAndPlayers("Włączono Timings. Oczekuję 3 minuty na zbieranie danych...");

        new BukkitRunnable() {
            @Override
            public void run() {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "timings paste");
                sendMessageToConsoleAndPlayers("Komenda timings paste została wykonana. Oczekuję na wygenerowanie raportu...");

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        readLatestTimingsLog();
                    }
                }.runTaskLater(plugin, 200L); // 10 sekund
            }
        }.runTaskLater(plugin, 3 * 90 * 20L); // 3 i pół minuty
    }

    private void startSparkAnalysis() {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "spark profiler start");
        sendMessageToConsoleAndPlayers("Włączono Spark Profiler. Oczekuję 3 minuty na zbieranie danych...");

        new BukkitRunnable() {
            @Override
            public void run() {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "spark profiler stop");
                sendMessageToConsoleAndPlayers("Komenda spark profiler stop została wykonana. Oczekuję na wygenerowanie raportu...");

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        readLatestSparkLog();
                    }
                }.runTaskLater(plugin, 200L); // 10 sekund
            }
        }.runTaskLater(plugin, 1 * 30 * 20L); // 3 i pół minuty
    }

    public void readLatestTimingsLog() {
        sendMessageToConsoleAndPlayers("Szukam najnowszego linku raportu Timings w pliku logów...");

        String timingsURL = null;
        String pathToLogsFile = "logs/latest.log";
        File logsFile = new File(pathToLogsFile);

        if (!logsFile.exists()) {
            sendMessageToConsoleAndPlayers("Plik logs/latest.log nie istnieje!");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(logsFile))) {
            List<String> logsLines = new ArrayList<>();
            String line;

            while ((line = reader.readLine()) != null) {
                logsLines.add(line.trim());
            }

            for (int i = logsLines.size() - 1; i >= 0; i--) {
                line = logsLines.get(i);
                if (line.startsWith("https://timings.aikar.co/dev/?id=")) {
                    timingsURL = line.trim();
                    sendMessageToConsoleAndPlayers("Znaleziono link do raportu Timings: " + timingsURL);
                    break;
                }
            }

            if (timingsURL == null) {
                sendMessageToConsoleAndPlayers("Nie znaleziono linku raportu Timings w logach.");
            } else {
                generateTimingsReport(timingsURL);
            }
        } catch (IOException e) {
            sendMessageToConsoleAndPlayers("Błąd podczas odczytu pliku logs/latest.log: " + e.getMessage());
        }
    }

    public void readLatestSparkLog() {
        sendMessageToConsoleAndPlayers("Szukam najnowszego linku raportu Spark w pliku logów...");

        String sparkURL = null;
        String pathToLogsFile = "logs/latest.log";
        File logsFile = new File(pathToLogsFile);

        if (!logsFile.exists()) {
            sendMessageToConsoleAndPlayers("Plik logs/latest.log nie istnieje!");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(logsFile))) {
            String line;

            // Przeszukiwanie logów od końca
            List<String> logsLines = new ArrayList<>();
            while ((line = reader.readLine()) != null) {
                logsLines.add(line.trim());
            }

            for (int i = logsLines.size() - 1; i >= 0; i--) {
                line = logsLines.get(i);
                if (line.contains("https://spark.lucko.me/")) {
                    int urlStartIndex = line.indexOf("https://spark.lucko.me/");
                    sparkURL = line.substring(urlStartIndex).trim();
                    sendMessageToConsoleAndPlayers("Znaleziono link do raportu Spark: " + sparkURL);
                    break;
                }
            }

            if (sparkURL == null) {
                sendMessageToConsoleAndPlayers("Nie znaleziono linku raportu Spark w logach.");
            } else {
                generateSparkReport(sparkURL);
            }
        } catch (IOException e) {
            sendMessageToConsoleAndPlayers("Błąd podczas odczytu pliku logs/latest.log: " + e.getMessage());
        }
    }


    private void generateTimingsReport(String url) {
        sendMessageToConsoleAndPlayers("Próba pobrania raportu Timings w surowym formacie...");

        if (url.contains("/dev/?id=")) {
            url = url.replace("/dev/?id=", "/data.php?id=");
        }

        String finalUrl = url;
        new BukkitRunnable() {
            @Override
            public void run() {
                try {
                    HttpURLConnection connection = (HttpURLConnection) new URL(finalUrl).openConnection();
                    connection.setRequestMethod("GET");
                    connection.setConnectTimeout(5000);
                    connection.setReadTimeout(5000);

                    BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line).append("\n");
                    }
                    reader.close();

                    sendMessageToConsoleAndPlayers("Otrzymane dane Timings:\n" + response.toString());
                    sendToAI(response.toString());
                } catch (Exception e) {
                    sendMessageToConsoleAndPlayers("Błąd podczas pobierania raportu Timings: " + e.getMessage());
                }
            }
        }.runTaskAsynchronously(plugin);
    }

    private void generateSparkReport(String url) {
        sendMessageToConsoleAndPlayers("Próba pobrania raportu Spark w surowym formacie...");

        // Upewnij się, że URL kończy się na `/json` dla odpowiednich danych w formacie JSON
        if (url.startsWith("https://spark.lucko.me/")) {
            url = url + "?raw=1";
        }

        String finalUrl = url;
        new BukkitRunnable() {
            @Override
            public void run() {
                try {
                    HttpURLConnection connection = (HttpURLConnection) new URL(finalUrl).openConnection();
                    connection.setRequestMethod("GET");
                    connection.setConnectTimeout(5000);
                    connection.setReadTimeout(5000);

                    int responseCode = connection.getResponseCode();
                    if (responseCode == HttpURLConnection.HTTP_NOT_FOUND) {
                        sendMessageToConsoleAndPlayers("Błąd 404: Nie znaleziono raportu Spark pod wskazanym adresem.");
                        return;
                    } else if (responseCode != HttpURLConnection.HTTP_OK) {
                        sendMessageToConsoleAndPlayers("Błąd: Serwer zwrócił kod " + responseCode);
                        return;
                    }

                    BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line).append("\n");
                    }
                    reader.close();

                    sendMessageToConsoleAndPlayers("Raport Spark został pomyślnie pobrany.");
                    sendToAI(response.toString());
                } catch (IOException e) {
                    sendMessageToConsoleAndPlayers("Błąd podczas pobierania raportu Spark: " + e.getMessage());
                }
            }
        }.runTaskAsynchronously(plugin);
    }



    private void sendToAI(String reportContent) {
        sendMessageToConsoleAndPlayers("Wysyłanie raportu do AI...");


        //String system = "Jesteś Jarvis wirtualny asystent serwera FrytaCraft.pl Twoim Zadaniem jest Analizowanie Timingsów lub logów Spark w celu pomocy administracji w zlokalizowaniu lagów na serwerze";
        String message = "Pomóż administracji w zlokalizowaniu spadku TPS na podstawie tego raportu " + reportContent;
        String threadID = new Thread(plugin).getUserThread("AIAnalisyngLowTPSOnSerwer");

        String aiResponse = new AssistantSendMessage(plugin).sendMessageToAI(message, threadID,"AIAnalisyngLowTPSOnSerwer");

        if (aiResponse != null && !aiResponse.isEmpty()) {
            sendMessageToConsoleAndPlayers("Odpowiedź AI:\n" + aiResponse);
        } else {
            sendMessageToConsoleAndPlayers("AI nie zwróciło odpowiedzi.");
        }
    }

    private double getTPS() {
        return Bukkit.getServer().getTPS()[0];
    }

    private boolean isPurpurServer() {
        //return Bukkit.getVersion().toLowerCase().contains("purpur");
        return Bukkit.getVersion().toLowerCase().contains("pro");
    }

    private void sendMessageToConsoleAndPlayers(String message) {
        Bukkit.getLogger().info("[WerseJarvis]: " + message);
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.hasPermission("jarvis.op")) {
                message.replace("Odpowiedź AI:\n", "");
                message.replace("Wysyłanie raportu do AI...", "Analizuję przesłany raport...");
                String fullMessage = PREFIX + " " + message;
                player.sendMessage(fullMessage);
            }
        }
    }
}
