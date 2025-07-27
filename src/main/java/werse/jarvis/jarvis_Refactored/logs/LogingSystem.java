package werse.jarvis.jarvis_Refactored.logs;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class LogingSystem {

    private final JavaPlugin plugin;
    private boolean logs;

    public LogingSystem(JavaPlugin plugin) {
        this.plugin = plugin;
        this.logs = plugin.getConfig().getBoolean("logs");
    }

    public void logToConsole(String type, String message) {
        if (logs) {
            String prefix = "[WerseJarvisLogs]";
            Bukkit.getLogger().info(prefix + " " + type + " " + message);
        }

    }
}
