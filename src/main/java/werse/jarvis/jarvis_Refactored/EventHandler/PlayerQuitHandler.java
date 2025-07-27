package werse.jarvis.jarvis_Refactored.EventHandler;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.Commands.JarvisChatSessionManager;

public class PlayerQuitHandler implements Listener {

    public PlayerQuitHandler(JavaPlugin plugin) {

    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {

        Player player = event.getPlayer();
        boolean isEnabled = JarvisChatSessionManager.isEnabled(player);

        if (isEnabled) {
            JarvisChatSessionManager.toggle(player);
        }
    }
}
