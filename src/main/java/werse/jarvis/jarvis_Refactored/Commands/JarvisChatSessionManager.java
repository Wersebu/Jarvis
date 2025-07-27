package werse.jarvis.jarvis_Refactored.Commands;

import org.bukkit.Color;
import org.bukkit.entity.Player;
import werse.jarvis.jarvis_Refactored.FoldersData.SaveChat;
import werse.jarvis.jarvis_Refactored.Jarvis_Refactored;

import java.util.HashMap;

public class JarvisChatSessionManager {

    private static final HashMap<String, Boolean> sessionMap = new HashMap<>();


    public static boolean isEnabled(Player player) {
        return sessionMap.getOrDefault(player.getUniqueId().toString(), false);
    }

    public static void toggle(Player player) {
        String uuid = player.getUniqueId().toString();
        sessionMap.put(uuid, !sessionMap.getOrDefault(uuid, false));
        if (sessionMap.get(uuid)) {
            player.sendMessage("Włączono tryb rozmowy z AI");
            new SaveChat(Jarvis_Refactored.getPlugin(Jarvis_Refactored.class)).savePlayersAndAIChat(player.getName(), "Włączył tryb rozmowy z AI", false);
        } else {
            player.sendMessage("Wyłączono tryb rozmowy z AI");
            new SaveChat(Jarvis_Refactored.getPlugin(Jarvis_Refactored.class)).savePlayersAndAIChat(player.getName(), "Wyłączył tryb rozmowy z AI", false);
        }
    }
}
