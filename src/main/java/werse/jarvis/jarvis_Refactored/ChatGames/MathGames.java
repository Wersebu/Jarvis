package werse.jarvis.jarvis_Refactored.ChatGames;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import werse.jarvis.jarvis_Refactored.AICode.AIConnect;
import werse.jarvis.jarvis_Refactored.FoldersData.SaveChat;
import werse.jarvis.jarvis_Refactored.Jarvis_Refactored;

public class MathGames {
    private static boolean gameRunning = false;
    private static int result;
    private final JavaPlugin plugin;
    private final AIConnect aiConnect;
    private final SaveChat saveChat;

    public MathGames(JavaPlugin plugin) {
        this.plugin = plugin;
        this.aiConnect = new AIConnect(plugin);
        this.saveChat = new SaveChat(plugin);
    }

    public void startGame() {
        if (gameRunning) return;

        int a = (int)(Math.random() * 100);
        int b = (int)(Math.random() * 100);
        result = a + b;
        gameRunning = true;

        Bukkit.broadcastMessage(aiConnect.aiGetPrefix() + "Policz ile to: " + a + " + " + b);
        Bukkit.broadcastMessage(aiConnect.aiGetPrefix() + "Masz 20 sekund...");
        saveChat.saveDaylyChat("[JarvisChatGames]: ", "Policz ile to: " + a + " + " + b);
        saveChat.saveDaylyChat("[JarvisChatGames]: ", "Masz 20 sekund...");

        new BukkitRunnable() {
            @Override
            public void run() {
                if (gameRunning) {
                    gameRunning = false;
                    Bukkit.broadcastMessage(aiConnect.aiGetPrefix() + "Nikt nie udzielił poprawnej odpowiedzi.");
                    saveChat.saveDaylyChat("[JarvisChatGames]: ", "Nikt nie udzielił poprawnej odpowiedzi.");
                    Bukkit.getLogger().info("Oczwekiwana odpowiedź to: " + (a + b));
                }
            }
        }.runTaskLater(Jarvis_Refactored.getPlugin(Jarvis_Refactored.class), 20 * 20); // 20 sekund
    }

    public void checkAnswer(Player player, String message) {
        if (!gameRunning) return;

        try {
            int answer = Integer.parseInt(message);
            if (answer == result) {
                gameRunning = false;
                Bukkit.broadcastMessage(aiConnect.aiGetPrefix() + player.getName() + " zwycięża!");
                saveChat.saveDaylyChat("[JarvisChatGames]: ", player.getName() + " zwycięża!");
            }
        } catch (NumberFormatException ignored) {
        }
    }
}
