package werse.jarvis.jarvis_Refactored.EventHandler;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class PlayerChatHandler implements Listener {

    private final JarvisChatProcessor jarvisChatProcessor;

    public PlayerChatHandler(JavaPlugin plugin) {
        this.jarvisChatProcessor = new JarvisChatProcessor(plugin);
    }

    @EventHandler
    public void onPlayerChat(PlayerChatEvent event) {

        if (event.getPlayer().hasPermission("jarvis.op")) {
            jarvisChatProcessor.handleAdminChat(event);
        } else {
            jarvisChatProcessor.handlePlayerChat(event);
        }
        if (event.getMessage().toLowerCase().contains("@jarvis")) {
            jarvisChatProcessor.pingJarvis(event);
        }
    }

}
