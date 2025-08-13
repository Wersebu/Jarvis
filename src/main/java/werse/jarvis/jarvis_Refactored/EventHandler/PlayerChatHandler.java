package werse.jarvis.jarvis_Refactored.EventHandler;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.AIConnect;
import werse.jarvis.jarvis_Refactored.ChatGames.FastTyping;
import werse.jarvis.jarvis_Refactored.ChatGames.MathGames;

public class PlayerChatHandler implements Listener {

    private final JarvisChatProcessor jarvisChatProcessor;
    private final AIConnect aiConnect;
    private final String ai_ping;

    public PlayerChatHandler(JavaPlugin plugin) {
        this.jarvisChatProcessor = new JarvisChatProcessor(plugin);
        this.aiConnect = new AIConnect(plugin);
        this.ai_ping = aiConnect.ai_ping();
    }

    @EventHandler
    public void onPlayerChat(PlayerChatEvent event) {

        if (event.getPlayer().hasPermission("jarvis.op")) {
            jarvisChatProcessor.handleAdminChat(event);
        } else {
            jarvisChatProcessor.handlePlayerChat(event);
        }
        if (event.getMessage().toLowerCase().contains(ai_ping)) {
            jarvisChatProcessor.pingJarvis(event);
        }
        FastTyping.getInstance().checkTyping(event.getPlayer(), event.getMessage());
        MathGames.getInstance().checkAnswer(event.getPlayer(), event.getMessage());
    }

}
