package werse.jarvis.jarvis_Refactored.EventHandler;

import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class MobSpawnHandler implements Listener {

    private JavaPlugin plugin;
    private final boolean blockanoyingmob_enabled = plugin.getConfig().getBoolean("general.blockanoyingmob.enabled");

    public MobSpawnHandler(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMobSpawn(CreatureSpawnEvent event) {

        if (blockanoyingmob_enabled) {

            String worldName = event.getEntity().getWorld().getName();
            EntityType type = event.getEntityType();
            String mobName = event.getEventName();
            List<String> blockedWorlds = plugin.getConfig().getStringList("general.blockanoyingmob.worlds");
            List<String> blockedMobs = plugin.getConfig().getStringList("general.blockanoyingmob.moblist");

            if (!blockedWorlds.contains(worldName)) {
                return;
            }


            if (!blockedMobs.contains(type.name())) {
                return; // jeśli typ moba nie jest na liście, nie blokujemy go
            }

            boolean isBlockedMob = blockedMobs.stream()
                    .map(String::toUpperCase)
                    .anyMatch(mobName::equals);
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
            }

//            String blockanoyingmobsinworld = plugin.getConfig().getString("blockanoyingmobsinworld");
//            if (event.getEntity().getWorld().getName().equals(blockanoyingmobsinworld)) {
//                EntityType type = event.getEntityType();
//
//                if (AggressiveMob.isAggressive(type)) {
//                    switch (event.getSpawnReason()) {
//                        case SPAWNER:
//                        case CUSTOM:
//                        case COMMAND:
//                            return;
//                        default:
//                            event.setCancelled(true);
//                    }
//                }
//            }
        }
    }
}
