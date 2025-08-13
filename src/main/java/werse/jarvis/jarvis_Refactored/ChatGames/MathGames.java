package werse.jarvis.jarvis_Refactored.ChatGames;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import werse.jarvis.jarvis_Refactored.AICode.AIConnect;
import werse.jarvis.jarvis_Refactored.FoldersData.SaveChat;
import werse.jarvis.jarvis_Refactored.Jarvis_Refactored;

import java.util.List;

public class MathGames {
    private static boolean gameRunning = false;
    private static int result;
    private final JavaPlugin plugin;
    private final AIConnect aiConnect;
    private final SaveChat saveChat;
    private final List<String> rewards;
    private static MathGames instance;

    public MathGames(JavaPlugin plugin) {
        this.plugin = plugin;
        this.aiConnect = new AIConnect(plugin);
        this.saveChat = new SaveChat(plugin);
        this.rewards = plugin.getConfig().getStringList("general.chatgame.math.rewards");
        instance = this;
    }

    public void startGame() {
        if (gameRunning) return;

        int a = (int)(Math.random() * 100);
        int b = (int)(Math.random() * 100);
        result = a + b;
        gameRunning = true;

        Bukkit.broadcastMessage(aiConnect.PREFIX_NEW() + "Policz ile to: " + a + " + " + b);
        Bukkit.broadcastMessage(aiConnect.PREFIX_NEW() + "Masz 20 sekund...");
        saveChat.saveDaylyChat("[JarvisChatGames]: ", "Policz ile to: " + a + " + " + b);
        saveChat.saveDaylyChat("[JarvisChatGames]: ", "Masz 20 sekund...");

        new BukkitRunnable() {
            @Override
            public void run() {
                if (gameRunning) {
                    gameRunning = false;
                    Bukkit.broadcastMessage(aiConnect.PREFIX_NEW() + "Nikt nie udzielił poprawnej odpowiedzi.");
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
                Bukkit.broadcastMessage(aiConnect.PREFIX_NEW() + player.getName() + " zwycięża!");
                for (String s : rewards) {
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), s.replace("%player%", player.getName()));
                }
                saveChat.saveDaylyChat("[JarvisChatGames]: ", player.getName() + " zwycięża!");
            }
        } catch (NumberFormatException ignored) {
        }
    }

    public static MathGames getInstance() {
        return instance;
    }
}
