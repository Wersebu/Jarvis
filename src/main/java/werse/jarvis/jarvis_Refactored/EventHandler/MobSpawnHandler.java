package werse.jarvis.jarvis_Refactored.EventHandler;

import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.logs.LogingSystem;

import java.util.List;

public class MobSpawnHandler implements Listener {

    private final JavaPlugin plugin;
    private final LogingSystem logingSystem;
    private final boolean blockanoyingmob_enabled;
    private final boolean logs;


    public MobSpawnHandler(JavaPlugin plugin) {
        this.plugin = plugin;
        blockanoyingmob_enabled = plugin.getConfig().getBoolean("general.blockanoyingmob.enabled");
        this.logingSystem = new LogingSystem(plugin);
        this.logs = plugin.getConfig().getBoolean("general.logs");
    }

    @EventHandler
    public void onMobSpawn(CreatureSpawnEvent event) {

        if (blockanoyingmob_enabled) {

            String worldName = event.getEntity().getWorld().getName();
            EntityType type = event.getEntityType();
            String mobName = event.getEventName();
            String mobType = event.getEntityType().toString();

            List<String> blockedWorlds = plugin.getConfig().getStringList("general.blockanoyingmob.worlds");
            List<String> blockedMobs = plugin.getConfig().getStringList("general.blockanoyingmob.moblist");

            if (logs) {
                logingSystem.logToConsole("INFO", "--------------------");
                logingSystem.logToConsole("INFO", "New Mob Spawned! ");
                logingSystem.logToConsole("INFO", " World: " + worldName);
                logingSystem.logToConsole("INFO", " Type: " + type);
                logingSystem.logToConsole("INFO", " SpawnReason: " + event.getSpawnReason());
            }

            if (!blockedWorlds.contains(worldName)) {
                if (logs) {
                    logingSystem.logToConsole("INFO", "--------------------");
                    logingSystem.logToConsole("INFO", " Wrong world: " + worldName);
                }
                return;
            }


            if (!blockedMobs.contains(type.name())) {
                return;
            }

            boolean isBlockedMob = blockedMobs.stream()
                    .map(String::toUpperCase)
                    .anyMatch(mobType::equals);
            if (!isBlockedMob) {
                return;
            }

            switch (event.getSpawnReason()) {
                case SPAWNER:
                case CUSTOM:
                case COMMAND:
                    return;
                default:
                    event.setCancelled(true);
                    if (logs) {
                        logingSystem.logToConsole("INFO", "Blocked Event Spawn! ");
                    }
            }
        }
    }
}
