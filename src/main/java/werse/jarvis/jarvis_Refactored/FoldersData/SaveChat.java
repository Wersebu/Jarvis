package werse.jarvis.jarvis_Refactored.FoldersData;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class SaveChat {

    private final JavaPlugin plugin;
    private static final String PATH_TO_DATA_FOLDER_PlayersAIChats = "PlayersAIChats";
    private static final String PATH_TO_DATA_FOLDER_ChatLogs = "ChatLogs";

    public SaveChat(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    private static String pathToDataFile;

    public void saveDaylyChat(String userName, String message) {
        // Pobieranie aktualnej daty i czasu
        LocalDateTime localDate = LocalDateTime.now();
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        // Formatowanie ścieżki do pliku
        String formattedDate = localDate.format(dateTimeFormatter);
        pathToDataFile = PATH_TO_DATA_FOLDER_ChatLogs + "/" + formattedDate + ".txt";

        // Tworzenie folderu, jeśli nie istnieje
        File dataFolder = new File(plugin.getDataFolder(), PATH_TO_DATA_FOLDER_ChatLogs);
        if (!dataFolder.exists()) {
            dataFolder.mkdir();
        }

        // Tworzenie lub otwieranie pliku do zapisu
        File dataFile = new File(plugin.getDataFolder(), pathToDataFile);
        try (FileWriter fileWriter = new FileWriter(dataFile, true)) { // Dopisywanie do pliku
            // Zapisujemy wiadomość w formacie: userName: message
            fileWriter.write(userName + ": " + message + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void savePlayersAndAIChat(String userName, String message, boolean AIRespond) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            // Pobieranie aktualnej daty i czasu
            LocalDateTime localDate = LocalDateTime.now();
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            LocalTime localTime = LocalTime.now();
            DateTimeFormatter localTimeFormat = DateTimeFormatter.ofPattern("HH:mm:ss");

            // Formatowanie daty i czasu
            String formattedDate = localDate.format(dateTimeFormatter);
            String formattedTime = localTime.format(localTimeFormat);

            // Tworzenie ścieżek do folderu i pliku
            File dataFolder = new File(plugin.getDataFolder(), PATH_TO_DATA_FOLDER_PlayersAIChats);
            File userFolder = new File(dataFolder, userName);
            File userFile = new File(formattedDate + ".txt");
//            File dateFolder = new File(dataFolder, formattedDate); // Podfolder z datą
//            File dataFile = new File(dateFolder, userName + ".txt"); // Plik tekstowy dla użytkownika

            // Tworzenie folderów, jeśli nie istnieją
            if (!dataFolder.exists() && !dataFolder.mkdir()) {
                plugin.getLogger().warning("Nie udało się utworzyć folderu: " + dataFolder.getAbsolutePath());
                return;
            }

            if (!userFolder.exists() && !userFolder.mkdir()) {
                plugin.getLogger().warning("Nie udało się utworzyć folderu: " + userFolder.getAbsolutePath());
                return;
            }

            if (AIRespond) {
                // Tworzenie lub otwieranie pliku do zapisu
                try (FileWriter fileWriter = new FileWriter(userFile, true)) { // Dopisywanie do pliku
                    // Zapisujemy wiadomość w formacie: [HH:mm:ss] userName: message
                    fileWriter.write("[" + formattedTime + "] " + "Jarvis" + ": " + message + "\n");
                } catch (IOException e) {
                    plugin.getLogger().severe("Błąd podczas zapisywania danych do pliku: " + userFile.getAbsolutePath());
                    e.printStackTrace();
                }
            } else {
                // Tworzenie lub otwieranie pliku do zapisu
                try (FileWriter fileWriter = new FileWriter(userFile, true)) { // Dopisywanie do pliku
                    // Zapisujemy wiadomość w formacie: [HH:mm:ss] userName: message
                    fileWriter.write("[" + formattedTime + "] " + userName + ": " + message + "\n");
                } catch (IOException e) {
                    plugin.getLogger().severe("Błąd podczas zapisywania danych do pliku: " + userFile.getAbsolutePath());
                    e.printStackTrace();
                }
            }
        });

    }

    public static String getPathToDataFile() {
        return pathToDataFile;
    }
}
