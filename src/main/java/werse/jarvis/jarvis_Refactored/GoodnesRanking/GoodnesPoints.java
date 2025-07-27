package werse.jarvis.jarvis_Refactored.GoodnesRanking;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;

public class GoodnesPoints {
    private final JavaPlugin plugin;
    private static String pathToDataFolder = "GoodnesRanking";
    private static String pathToDataFile = pathToDataFolder + "/PlayersPoints.yml";
    private final boolean logs;

    public GoodnesPoints(JavaPlugin plugin) {
        this.plugin = plugin;
        this.logs = Boolean.parseBoolean(plugin.getConfig().getString("logs"));
    }

    public void writePoints(String userName, int points) {
        // Tworzenie folderu, jeśli nie istnieje

        File dataFolder = new File(plugin.getDataFolder(), pathToDataFolder);
        if (!dataFolder.exists()) {
            dataFolder.mkdir();
        }

        // Tworzenie lub otwieranie pliku do zapisu
        File dataFile = new File(plugin.getDataFolder(), pathToDataFile);
        try (FileWriter fileWriter = new FileWriter(dataFile, true)) {
            // Zapisujemy wiadomość w formacie: userName: message
            fileWriter.write(userName + ": " + points + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void checkIsPlayerInRanking(String userName) {
        File dataFile = new File(plugin.getDataFolder(), pathToDataFile);

        // Upewnij się, że plik istnieje
        if (!dataFile.exists()) {
            try {
                dataFile.getParentFile().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
                return;
            }
        }
        boolean found = false;


        try (BufferedReader reader = new BufferedReader(new FileReader(dataFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.split(":")[0].trim().equalsIgnoreCase(userName)) {
                    found = true;
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (!found) {
            // Dodaj gracza z domyślną wartością 1000
            writePoints(userName, 1000);
            if (logs) {
                Bukkit.getLogger().info("[JarvisGoodnesPoints] Dodano nowego gracza do rankingu: " + userName);
            }
        }
    }

    public String getRangingPlayers() {
        String result = "Ranking Dobroci Graczy";
        File dataFile = new File(plugin.getDataFolder(), pathToDataFile);

        try (BufferedReader reader = new BufferedReader(new FileReader(dataFile))) {

            String line;
            while ((line = reader.readLine()) != null) {
                result = result + line + "\n";
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }
}
