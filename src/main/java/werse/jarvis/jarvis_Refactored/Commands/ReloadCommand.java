package werse.jarvis.jarvis_Refactored.Commands;

import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.AIConnect;
import werse.jarvis.jarvis_Refactored.Jarvis_Refactored;

public class ReloadCommand {

    private final JavaPlugin plugin;
    private final String jarvisPrefix;

    public ReloadCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        this.jarvisPrefix = new AIConnect(plugin).aiGetPrefix();
    }

    public void reloadCommand(CommandSender sender) {
        plugin.reloadConfig();
        sender.sendMessage(jarvisPrefix + "Przeładowano konfigurację pluginu");
    }
}
