package werse.jarvis.jarvis_Refactored.EventHandler;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.AIConnect;
import werse.jarvis.jarvis_Refactored.AICode.AssistantSendMessage;
import werse.jarvis.jarvis_Refactored.AICode.Thread.Thread;
import werse.jarvis.jarvis_Refactored.Commands.FormattedInventory;
import werse.jarvis.jarvis_Refactored.Commands.JarvisChatSessionManager;
import werse.jarvis.jarvis_Refactored.Decorations.ColorChat;
import werse.jarvis.jarvis_Refactored.FoldersData.SaveChat;
import werse.jarvis.jarvis_Refactored.GoodnesRanking.GoodnesPoints;
import werse.jarvis.jarvis_Refactored.PlaceholderAPI.PlaceholderGet;
import werse.jarvis.jarvis_Refactored.Toast.Toast;
import werse.jarvis.jarvis_Refactored.logs.LogingSystem;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JarvisChatProcessor {

    private final JavaPlugin plugin;
    private final FormattedInventory formattedInventory;
    private final SaveChat saveChat;
    private final PlaceholderGet placeholderGet;
    private final Thread thread;
    private final AssistantSendMessage assistantSendMessage;
    private final AIConnect aiConnect;
    private final GoodnesPoints goodnesPoints;
    private final Toast toast;
    private final LogingSystem logingSystem;
    private final int DEAFULT_GOODNES_POINTS = 1000;
    private final Boolean ai_ping_enabled;

    public JarvisChatProcessor(JavaPlugin plugin) {
        this.plugin = plugin;
        this.formattedInventory = new FormattedInventory(plugin);
        this.saveChat = new SaveChat(plugin);
        this.placeholderGet = new PlaceholderGet();
        this.thread = new Thread(plugin);
        this.assistantSendMessage = new AssistantSendMessage(plugin);
        this.aiConnect = new AIConnect(plugin);
        this.goodnesPoints = new GoodnesPoints(plugin);
        this.toast = new Toast();
        this.logingSystem = new LogingSystem(plugin);
        this.ai_ping_enabled = aiConnect.ai_ping_enabled();

    }

    public void handleAdminChat(PlayerChatEvent event) {

        Player player = event.getPlayer();
        String userName = event.getPlayer().getName();
        String jarvisPrefix = aiConnect.PREFIX_NEW();

        boolean isEnabled = JarvisChatSessionManager.isEnabled(player);

        if (isEnabled) {

            String infoOfOnlinePlayers = formattedInventory.getAllOnlinePlayers() + "Aktualna Data i godzina: " + LocalDateTime.now().toString();
            Bukkit.getLogger().info("Informacje przesłane do AI jako admin: " + infoOfOnlinePlayers);
            String userMessage = event.getMessage();
            String userColorMessageNew = ColorChat.applyColors(aiConnect.admin_message_AI_Talk().replace("%player_name%", userName).replace("%player_message%", userMessage));
//            String userColorMessage = ColorChat.applyColors("&#FF00C4" + "✪ &#FF8600" + userName + "&#FF00C4 ✪ " + "&#0EFF00" + event.getMessage());

            saveChat.savePlayersAndAIChat(userName, userMessage, false);

            event.setCancelled(true);

            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                String questName = placeholderGet.parsePlaceholders(event.getPlayer(), "%beautyquests_started_ordered_1%");
                String questDesc = "";

                if (questName == null || questName.equalsIgnoreCase("No quests in progress.")) {
                    questName = "Brak aktywnego questa";
                    questDesc = "Gracz aktualnie nie wykonuje żadnego zadania.";
                } else {
                    StringBuilder questDescBuilder = new StringBuilder();
                    int n = 2;
                    while (true) {
                        String line = placeholderGet.parsePlaceholders(event.getPlayer(), "%beautyquests_started_ordered_" + n + "%");
                        if (line == null || line.isBlank()) break;

                        if (!line.toLowerCase().contains("kill")) {
                            questDescBuilder.append(line).append("\n");
                        }

                        n++;
                    }
                    questDesc = questDescBuilder.toString().trim();
                }


                event.getPlayer().sendMessage(userColorMessageNew);

                String message = "Przesyłam aktualne informacje o graczach online abyś mógł lepiej odpowiadać na pytania administracji: "
                        + "Lista zawiera Graczy online na serwerze "
                        + "Ekwipunek kazdego gracza, ich ping Świat w jakim się znajdują, dokłądne cordy, Stan konta $ w formacie gdzie K oznacza tysiące itd informacje czy gracze są wyciszeni jeśli tak to ile zostało do odciszenia "
                        + "Informacje czy dany gracz jest operatorem "
                        + infoOfOnlinePlayers
                        + " Nazwa Aktualnie wykonywanego zadania: " + questName
                        + " Opis aktualnie wykonywanego zadania: " + questDesc
                        + ". Admin " + userName
                        + " Zadał ostatnie pytanie: "
                        + userMessage;

                String threadID = thread.getUserThread(userName);

                String aiRespond = assistantSendMessage.sendMessageToAI(message, threadID, userName);

                event.getPlayer().sendMessage(jarvisPrefix + aiRespond);
                saveChat.savePlayersAndAIChat(userName, aiRespond, true);
            });
        } else {
            saveChat.saveDaylyChat(userName, event.getMessage());
        }
    }

    public void handlePlayerChat(PlayerChatEvent event) {

        Player player = event.getPlayer();
        String userName = event.getPlayer().getName();
        String jarvisPrefix = aiConnect.PREFIX_NEW();

        String playerMessage = event.getMessage();

        boolean isEnabled = JarvisChatSessionManager.isEnabled(player);

        if (isEnabled) {
            String userMessage = event.getMessage();
            String userColorMessageNew = ColorChat.applyColors(aiConnect.player_message_AI_Talk().replace("%player_name%", userName).replace("%player_message%", playerMessage));
//            String userColorMessage = ColorChat.applyColors("&#C8FF00" + "✪ &#FF8600" + userName + "&#C8FF00 ✪ " + "&#0EFF00" + event.getMessage());
            saveChat.savePlayersAndAIChat(userName, userMessage, false);
            String valutBalance = placeholderGet.parsePlaceholders(event.getPlayer(), "%vault_eco_balance_formatted%");
            String tokenAmout = placeholderGet.parsePlaceholders(event.getPlayer(), "%wersetokens_amount%");
            String valuesOfEffects = event.getPlayer().getActivePotionEffects().toString();
            String firstJoinDate = placeholderGet.parsePlaceholders(event.getPlayer(), "%player_first_join_date%");

            event.setCancelled(true);

            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {

                String questName = placeholderGet.parsePlaceholders(event.getPlayer(), "%beautyquests_started_ordered_1%");
                String questDesc = "";

                if (questName == null || questName.equalsIgnoreCase("No quests in progress.")) {
                    questName = "Brak aktywnego questa";
                    questDesc = "Gracz aktualnie nie wykonuje żadnego zadania.";
                } else {
                    StringBuilder questDescBuilder = new StringBuilder();
                    int n = 2;
                    while (true) {
                        String line = placeholderGet.parsePlaceholders(event.getPlayer(), "%beautyquests_started_ordered_" + n + "%");
                        if (line == null || line.isBlank()) break;

                        if (!line.toLowerCase().contains("kill")) {
                            questDescBuilder.append(line).append("\n");
                        }

                        n++;
                    }
                    questDesc = questDescBuilder.toString().trim();
                }

                event.getPlayer().sendMessage(userColorMessageNew);
                String dateAndTime = LocalDateTime.now().toString();
                int playerLevel = event.getPlayer().getLevel();
                String playerInventory = formattedInventory.getFormattedInventory(event.getPlayer().getInventory());

                String playerInfoText =
                        "Data i czas: " + dateAndTime + "\n" +
                                "Poziom gracza: " + playerLevel + "\n" +
                                "Stan konta $: " + valutBalance + "\n" +
                                "Tokeny: " + tokenAmout + "\n" +
                                "Aktywne efekty: " + valuesOfEffects + "\n" +
                                "Data pierwszego dołączenia: " + firstJoinDate + "\n" +
                                "Ekwipunek:\n" + playerInventory;

                String message = "Przesyłam informacje o graczu:\n" + playerInfoText
                        + " Nazwa Aktualnie wykonywanego zadania: " + questName
                        + " Opis aktualnie wykonywanego zadania: " + questDesc
                        +  ". Gracz " + userName +
                        " zadał pytanie: " + userMessage;

                String threadID = thread.getUserThread(userName);

                String aiRespond = assistantSendMessage.sendMessageToAI(message, threadID, userName);
                event.getPlayer().sendMessage(jarvisPrefix + aiRespond);
                saveChat.savePlayersAndAIChat(userName, aiRespond, true);
            });
        }
        else {
            saveChat.saveDaylyChat(userName, event.getMessage());
        }
    }

    public void welcomeNewPlayerByAI(PlayerJoinEvent event) {

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            Player player = event.getPlayer();
            String username = player.getName();
            String jarvisPrefix = aiConnect.PREFIX_NEW();

            JarvisChatSessionManager.toggle(player);

            String message = "Na nasz serwer właśnie dołączył nowy gracz o nicku: " + username + "Przywitaj się :)";
            String threadID = thread.getUserThread("AISayHelloToNewPlayer");

            String aiRespond = assistantSendMessage.sendMessageToAI(message, threadID, username);
            event.getPlayer().sendMessage(jarvisPrefix + aiRespond);
            goodnesPoints.writePoints(event.getPlayer().getName(), DEAFULT_GOODNES_POINTS);
        });


    }

    public void pingJarvis(PlayerChatEvent event) {

        if (ai_ping_enabled) {
            saveChat.saveDaylyChat(event.getPlayer().getName(),event.getMessage());
            toast.createNewToast(event.getPlayer(), Material.NETHER_STAR,0, "Wiadomość wysłana do AI");
            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {

                logingSystem.logToConsole("[Info]", "Znaleziono słowo: @Jarvis)");

                String pathToDataFile = SaveChat.getPathToDataFile();
                logingSystem.logToConsole("[Info]", "Pobrano lokalizacje logów rozmów: " + pathToDataFile);

                if (pathToDataFile != null) {
                    File logFile = new File(plugin.getDataFolder() + "/" + pathToDataFile);
                    List<String> logsLines = new ArrayList<>();

                    if (!logFile.exists()) {
                        // Jeśli plik nie istnieje, dodaj wiadomość zastępczą
                        logsLines.add("Dziś na czacie nikt o niczym nie rozmawiał.");
                        logingSystem.logToConsole("[Info]", "Plik logów nie istnieje: " + pathToDataFile);
                    } else {
                        try (BufferedReader reader = new BufferedReader(new FileReader(logFile))) {
                            String line;
                            while ((line = reader.readLine()) != null) {
                                logsLines.add(line.trim() + "\n");
                                logingSystem.logToConsole("[Info]", "Dodaję kolejną linijkę do bazy rozmowy dla AI: " + line.trim());
                            }
                        } catch (IOException e) {
                            Bukkit.getLogger().severe("Błąd podczas odczytu logów czatu: " + e.getMessage());
                            e.printStackTrace();
                            logsLines.clear();
                            logsLines.add("Nie udało się odczytać historii rozmowy z pliku.");
                        }
                    }

                    logingSystem.logToConsole("[Info]", "Oto historia rozmowy:\n" + logsLines);

                    String message = "Oto historia dzisiejszej rozmowy czatu. Na jej podstawie odpowiedz tylko na ostatnie pytanie gracza:\n" + logsLines;
                    String username = "AIPingedOnChat";
                    String threadID = thread.getUserThread(username);

                    String response = assistantSendMessage.sendMessageToAI(message, threadID, username);
                    Bukkit.getServer().broadcastMessage(aiConnect.PREFIX_NEW() + response);
                    saveChat.saveDaylyChat("[Jarvis]",response);
                }
            });
        } else {
            logingSystem.logToConsole("[Info]", "You just tried to ping AI but its not enabled in config.yml if you want to use this future set -> ai_ping enabled = true");
        }


    }
}
