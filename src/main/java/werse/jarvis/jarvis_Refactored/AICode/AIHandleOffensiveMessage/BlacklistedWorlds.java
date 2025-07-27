package werse.jarvis.jarvis_Refactored.AICode.AIHandleOffensiveMessage;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class BlacklistedWorlds {
    private final JavaPlugin plugin;
    private static String pathToDataFolder = "BlockedWorlds";
    private static String pathToDataFile;


    public BlacklistedWorlds(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void saveBlacklistedWords(String banedWorld) {
        pathToDataFile = pathToDataFolder + "/" + "BlacklistedWords.txt";
        File dataFolder = new File(plugin.getDataFolder(), pathToDataFolder);
        File dataFile = new File(plugin.getDataFolder(), pathToDataFile);

        if (!dataFolder.exists()) {
            dataFolder.mkdir();
        }
        if (!dataFile.exists()) {
            dataFile.mkdir();
        }

        try (FileWriter fileWriter = new FileWriter(dataFile, true)) {
            fileWriter.write(banedWorld + "\n");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
