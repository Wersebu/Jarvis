package werse.jarvis.jarvis_Refactored.logs;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.AIConnect;

public class LogingSystem {

    private final JavaPlugin plugin;
    private boolean logs;
    private final AIConnect aiConnect;

    public LogingSystem(JavaPlugin plugin) {
        this.plugin = plugin;
        this.aiConnect = new AIConnect(plugin);
        this.logs = aiConnect.logs_new();
//        this.logs = plugin.getConfig().getBoolean("logs");
    }

    public void logToConsole(String type, String message) {
        if (logs) {
            String prefix = "[WerseJarvisLogs]";
            Bukkit.getLogger().info(prefix + " " + type + " " + message);
        }

    }
}
