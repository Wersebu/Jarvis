package werse.jarvis.jarvis_Refactored.ChatGames;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import werse.jarvis.jarvis_Refactored.AICode.AIConnect;
import werse.jarvis.jarvis_Refactored.FoldersData.SaveChat;
import werse.jarvis.jarvis_Refactored.Jarvis_Refactored;

import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class FastTyping {
    private static boolean gameRunning = false;
    private static final HashMap<UUID, String> activeChallenge = new HashMap<>();
    private static String expectedString;
    private static UUID winner;
    private static final Random random = new Random();
    private final AIConnect aiConnect;
    private final JavaPlugin plugin;
    private final SaveChat saveChat;
    private final List<String> rewards;
    private static FastTyping instance;

    public FastTyping(JavaPlugin plugin) {
        this.plugin = plugin;
        this.aiConnect = new AIConnect(plugin);
        this.saveChat = new SaveChat(plugin);
        this.rewards = plugin.getConfig().getStringList("general.chatgame.fasttyping.rewards");
        instance = this;
    }

    public void startChallenge() {
        if (gameRunning) return;

        expectedString = generateRandomString(10);
        gameRunning = true;
        winner = null;

        Bukkit.broadcastMessage(aiConnect.PREFIX_NEW() +  "Przepisz ten ciąg jak najszybciej: " + ChatColor.GREEN + expectedString);
        saveChat.saveDaylyChat("[JarvisChatGames] ", "Przepisz ten ciąg jak najszybciej: " + expectedString);
        Bukkit.broadcastMessage(aiConnect.PREFIX_NEW() + "Masz 10 sekund...");
        saveChat.saveDaylyChat("[JarvisChatGames]: ", "Masz 10 sekund...");

        new BukkitRunnable() {
            @Override
            public void run() {
                if (gameRunning) {
                    gameRunning = false;
                    if (winner == null) {
                        Bukkit.broadcastMessage(aiConnect.PREFIX_NEW() + "Nikt nie przepisał ciągu poprawnie na czas.");
                        saveChat.saveDaylyChat("[JarvisChatGames]: ", "Nikt nie przepisał ciągu poprawnie na czas.");
                    }
                }
            }
        }.runTaskLater(Jarvis_Refactored.getPlugin(Jarvis_Refactored.class), 200L); // 10 sekund
    }

    public void checkTyping(Player player, String input) {
        if (!gameRunning) return;

        if (input.equals(expectedString)) {
            gameRunning = false;
            winner = player.getUniqueId();
            for (String s : rewards) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), s.replace("%player%", player.getName()));
            }
            Bukkit.broadcastMessage(aiConnect.PREFIX_NEW() + player.getName() + " zwycięża!");
            saveChat.saveDaylyChat("[JarvisChatGames]: ", player.getName() + " zwycięża");
        }
    }

    private static String generateRandomString(int length) {
        String characters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(characters.charAt(random.nextInt(characters.length())));
        }
        return sb.toString();
    }

    public static FastTyping getInstance() {
        return instance;
    }
}
