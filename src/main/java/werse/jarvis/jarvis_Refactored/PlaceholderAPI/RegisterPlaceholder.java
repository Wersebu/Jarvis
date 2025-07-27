package werse.jarvis.jarvis_Refactored.PlaceholderAPI;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import werse.jarvis.jarvis_Refactored.Commands.JarvisChatSessionManager;

public class RegisterPlaceholder extends PlaceholderExpansion {

    private final JavaPlugin plugin;

    public RegisterPlaceholder(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "wersejarvis";
    }

    @Override
    public @NotNull String getAuthor() {
        return plugin.getPluginMeta().getAuthors().getFirst();
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null || params == null) {
            return null;
        }

        Player playerP = player.getPlayer();

        if (params.equalsIgnoreCase("chat")) {

            boolean isChatActive = JarvisChatSessionManager.isEnabled(playerP);

            return String.valueOf(isChatActive);
        }
        return null;
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null || params == null) {
            return null;
        }

        if (params.equalsIgnoreCase("chat")) {
            boolean isChatActive = JarvisChatSessionManager.isEnabled(player.getPlayer());

            return String.valueOf(isChatActive);
        }
        return null;
    }
}
