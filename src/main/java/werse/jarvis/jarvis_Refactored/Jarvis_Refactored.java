package werse.jarvis.jarvis_Refactored;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.CheckTimings;
import werse.jarvis.jarvis_Refactored.Commands.CommandsHandler;
import werse.jarvis.jarvis_Refactored.DeathEvents.FunnyDeathHandler;
import werse.jarvis.jarvis_Refactored.Decorations.ConsoleColors;
import werse.jarvis.jarvis_Refactored.Decorations.ServerStartAIWelcome;
import werse.jarvis.jarvis_Refactored.EventHandler.*;
import werse.jarvis.jarvis_Refactored.FakePlayer.FakePlayerManager;
import werse.jarvis.jarvis_Refactored.PlaceholderAPI.RegisterPlaceholder;
import werse.jarvis.jarvis_Refactored.ReportSystem.ReportSystem;

import java.io.File;

public final class Jarvis_Refactored extends JavaPlugin {

    private File deathMessagesFile;
    private FileConfiguration deathMessagesConfig;
    private FunnyDeathHandler funnyDeathHandler;
    private FakePlayerManager fakePlayerManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ConsoleColors.displayStartupMessage(this);

        //fakePlayerManager = new FakePlayerManager(this);

//        if (getConfig().getBoolean("general.TAB_FakePlayer.enabled")) {
//            Bukkit.getScheduler().runTaskLater(this, () -> fakePlayerManager.spawnFakePlayer(), 40L);
//        }

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") == null) {
            getLogger().warning("PlaceholderAPI nie jest zainstalowany!");
            return;
        }

        registerEvents(); // <- potem zarejestruj listenery które go używają
        CheckTimings checkTimings = new CheckTimings(this);
        checkTimings.monitorTPSAndAnalyze();
        getServer().getPluginManager().registerEvents(checkTimings, this);
        createDeathMessagesConfig();

        funnyDeathHandler = new FunnyDeathHandler(this);

        if (getCommand("jarvis") != null) {
            getCommand("jarvis").setExecutor(new CommandsHandler(this));
        } else {
            getLogger().severe("Komenda /jarvis nie została zdefiniowana w plugin.yml!");
        }

        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            new ServerStartAIWelcome(this).aiWelcomeOnRestart();
        });
    }

    @Override
    public void onDisable() {
        if (fakePlayerManager != null) {
            fakePlayerManager.removeFakePlayer();
        }
        // Plugin shutdown logic
    }

    private void registerEvents() {
        getServer().getPluginManager().registerEvents(new ReportSystem(this), this);
        getServer().getPluginManager().registerEvents(new PlayerChatHandler(this), this);
        getServer().getPluginManager().registerEvents(new PlayerJoinHandler(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitHandler(this), this);
        getServer().getPluginManager().registerEvents(new PlayerDeathHandler(this), this);
        getServer().getPluginManager().registerEvents(new MobSpawnHandler(this), this);
        new RegisterPlaceholder(this).register();
    }

    private void createDeathMessagesConfig() {
        deathMessagesFile = new File(getDataFolder(), "deathmessages.yml");

        // Jeśli nie istnieje, kopiujemy domyślny z zasobów (plugin.jar/resources)
        if (!deathMessagesFile.exists()) {
            saveResource("deathmessages.yml", false);
        }

        deathMessagesConfig = YamlConfiguration.loadConfiguration(deathMessagesFile);
    }

    public FunnyDeathHandler getFunnyDeathHandler() {
        return funnyDeathHandler;
    }
}
