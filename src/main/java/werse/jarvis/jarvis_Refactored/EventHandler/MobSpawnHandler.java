package werse.jarvis.jarvis_Refactored.EventHandler;

import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.EventHandler.Enum.AggressiveMob;

public class MobSpawnHandler implements Listener {

    private JavaPlugin plugin;


    public MobSpawnHandler(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMobSpawn(CreatureSpawnEvent event) {

        String blockanoyingmobsinworld = plugin.getConfig().getString("blockanoyingmobsinworld");
        if (event.getEntity().getWorld().getName().equals(blockanoyingmobsinworld)) {
            EntityType type = event.getEntityType();

            if (AggressiveMob.isAggressive(type)) {
                switch (event.getSpawnReason()) {
                    case SPAWNER:
                    case CUSTOM:
                    case COMMAND:
                        return;
                    default:
                        event.setCancelled(true);
                }
            }
        }
    }
}
