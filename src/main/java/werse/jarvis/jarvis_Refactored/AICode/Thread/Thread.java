package werse.jarvis.jarvis_Refactored.AICode.Thread;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.logs.LogingSystem;

import java.io.*;
import java.util.HashMap;

public class Thread {

    private static final Logger log = LogManager.getLogger(Thread.class);
    private final JavaPlugin plugin;
    private static final String PATH_TO_DATA_FILE = "Threads/UsersThreads.yml";
    private final LogingSystem logingSystem;

    HashMap<String,String> userThreads = new HashMap<>();

    public Thread(JavaPlugin plugin) {
        this.plugin = plugin;
        this.logingSystem = new LogingSystem(plugin);
    }

    public void createNewThread(String user, String threadID) {

        File dataFile = new File(plugin.getDataFolder(), PATH_TO_DATA_FILE);
        if (!dataFile.exists()) {
            logingSystem.logToConsole("[Info]", "Plik " + PATH_TO_DATA_FILE + " nie istnieje");
            dataFile.getParentFile().mkdirs();
            logingSystem.logToConsole("[Info]", "Utworzono Foldery nadrzędne ");
            try {
                dataFile.createNewFile();
                logingSystem.logToConsole("[Info]", "Pomyślnie utworzono Plik " + PATH_TO_DATA_FILE);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        try {
            BufferedReader reader = new BufferedReader(new FileReader(dataFile));
            String line;

            logingSystem.logToConsole("[Info]", "Pobieram dane z pliku " + PATH_TO_DATA_FILE + " ...");
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":");;
                userThreads.put(parts[0], parts[1]);
            }
            reader.close();
            logingSystem.logToConsole("[Info]", "Dane pobrane poprawnie!");
            userThreads.putIfAbsent(user, threadID);
            logingSystem.logToConsole("[Info]", "Dodano nowego gracza do mapy jeśli nie istniał");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try {
            logingSystem.logToConsole("[Info]", "Zapisuję zaktualizowaną bazę Wątków graczy");
            FileWriter writer = new FileWriter(dataFile);
            for (String s : userThreads.keySet()) {
                writer.write(s + ":" + userThreads.get(s) + System.lineSeparator());
            }
            writer.close();
            logingSystem.logToConsole("[Info]", "Zapisano Plik Poprawnie!");


        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    public String getUserThread(String user) {
        File dataFile = new File(plugin.getDataFolder(), PATH_TO_DATA_FILE);
        if (!dataFile.exists()) return null;

        try (BufferedReader reader = new BufferedReader(new FileReader(dataFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length == 2 && parts[0].equalsIgnoreCase(user)) {
                    return parts[1].trim();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public void removeUserThread(String user) {

        File dataFile = new File(plugin.getDataFolder(), PATH_TO_DATA_FILE);

        try {
            BufferedReader reader = new BufferedReader(new FileReader(dataFile));
            String line;

            logingSystem.logToConsole("[Info]", "Pobieram dane z pliku " + PATH_TO_DATA_FILE + " ...");
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":");;
                userThreads.put(parts[0], parts[1]);
            }
            reader.close();
            logingSystem.logToConsole("[Info]", "Dane pobrane poprawnie!");
            if (userThreads.containsKey(user)) {
                userThreads.remove(user);
                logingSystem.logToConsole("[Info]", "Usunięto wątek gracza: " + user);
            } else {
                logingSystem.logToConsole("[Info]", "Brak wątku dla gracza: " + user);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try {
            logingSystem.logToConsole("[Info]", "Zapisuję zaktualizowaną bazę Wątków graczy");
            FileWriter writer = new FileWriter(dataFile);
            for (String s : userThreads.keySet()) {
                writer.write(s + ":" + userThreads.get(s) + System.lineSeparator());
            }
            writer.close();
            logingSystem.logToConsole("[Info]", "Zapisano Plik Poprawnie!");


        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
