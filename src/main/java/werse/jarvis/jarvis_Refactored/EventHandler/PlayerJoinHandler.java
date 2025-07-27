package werse.jarvis.jarvis_Refactored.EventHandler;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.Commands.JarvisChatSessionManager;
import werse.jarvis.jarvis_Refactored.GoodnesRanking.GoodnesPoints;

public class PlayerJoinHandler implements Listener {

    private final GoodnesPoints goodnesPoints;
    private final JarvisChatProcessor jarvisChatProcessor;

    public PlayerJoinHandler(JavaPlugin plugin) {
        this.goodnesPoints = new GoodnesPoints(plugin);
        this.jarvisChatProcessor = new JarvisChatProcessor(plugin);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {

        Player player = event.getPlayer();
        boolean isEnabled = JarvisChatSessionManager.isEnabled(player);

        goodnesPoints.checkIsPlayerInRanking(event.getPlayer().getName());

        if (!player.hasPlayedBefore()) {
            if (!isEnabled) {
                JarvisChatSessionManager.toggle(player);
            }
            jarvisChatProcessor.welcomeNewPlayerByAI(event);
        }
    }
}
