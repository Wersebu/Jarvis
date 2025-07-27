package werse.jarvis.jarvis_Refactored.EventHandler;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.DeathEvents.FunnyDeathHandler;

public class PlayerDeathHandler implements Listener {

    private final FunnyDeathHandler funnyDeathHandler;

    public PlayerDeathHandler(JavaPlugin plugin) {
        this.funnyDeathHandler = new FunnyDeathHandler(plugin);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (player.hasPermission("jarvis.funnydeathmessage.on")){
            funnyDeathHandler.sendFunnyDeathMessage(event);
        }
    }
}
