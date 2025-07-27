package werse.jarvis.jarvis_Refactored.DeathEvents;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.AIConnect;
import werse.jarvis.jarvis_Refactored.AICode.AssistantSendMessage;
import werse.jarvis.jarvis_Refactored.AICode.Thread.Thread;
import werse.jarvis.jarvis_Refactored.Commands.FormattedInventory;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FunnyDeathHandler {

    private final JavaPlugin plugin;
    private final AssistantSendMessage assistantSendMessage;
    private final AIConnect aiConnect;
    private final Thread thread;
    private ConfigurationSection deathMessagesConfig;
    private final FormattedInventory formattedInventory;
    private List<String> customWorlds;

    public FunnyDeathHandler(JavaPlugin plugin) {
        this.plugin = plugin;
        this.assistantSendMessage = new AssistantSendMessage(plugin);
        this.aiConnect = new AIConnect(plugin);
        this.thread = new Thread(plugin);
        this.formattedInventory = new FormattedInventory(plugin);

        loadDeathMessages();
    }

    public void sendFunnyDeathMessage(PlayerDeathEvent event) {

        Player player = event.getEntity();
        World playerWorld = event.getPlayer().getWorld();
        String PREFIX = aiConnect.aiGetPrefix();

        if (customWorlds.contains(playerWorld)) {
            String playersInWorld = getPlayersInWorld(playerWorld);
            String playerName = event.getPlayer().getName();
            String inventory = formattedInventory.getFormattedInventory(player.getInventory());

            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {

                String messageRaw = deathMessagesConfig.getConfigurationSection(event.getPlayer().getWorld().getName()).getString("message_value");
                String message = messageRaw;

                if (messageRaw.contains("%playername%")) {
                    message.replaceAll("%playername%", playerName);
                }

                if (messageRaw.contains("%all_players_in_world%")) {
                    message.replaceAll("%all_players_in_world%", playersInWorld);
                }

                if (messageRaw.contains("%inventory%")) {
                    message.replaceAll("inventory", inventory);
                }


                String threadID = thread.getUserThread("AISendFunnyDeathMessage");
                String aiMessage = assistantSendMessage.sendMessageToAI(message, threadID, "AISendFunnyDeathMessage");

                if (aiMessage != null && !aiMessage.isBlank()) {
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        Bukkit.broadcastMessage(PREFIX + aiMessage);
                    });
                }
            });
        } else {
            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                String playerName = player.getName();
                String worldName = player.getWorld().getName();
                Biome biome = player.getLocation().getBlock().getBiome();
                String heldItem = player.getInventory().getItemInMainHand().getType() != Material.AIR
                        ? player.getInventory().getItemInMainHand().getType().toString()
                        : "nic";
                boolean hasBed = player.getBedSpawnLocation() != null;

                String cause = "nieznana";
                String killer = "brak";

                var lastDamage = player.getLastDamageCause();
                if (lastDamage != null) {
                    cause = lastDamage.getCause().toString();

                    if (lastDamage instanceof EntityDamageByEntityEvent entityDamage) {
                        Entity damager = entityDamage.getDamager();

                        if (damager instanceof Player p) {
                            killer = p.getName();
                        } else if (damager instanceof LivingEntity mob) {
                            killer = mob.getType().toString();
                        } else if (damager instanceof Projectile proj) {
                            if (proj.getShooter() instanceof LivingEntity shooter) {
                                killer = shooter.getType().toString();
                            }
                        }
                    }
                }

                String message = String.format("""
                        Gracz %s zginął.
                        Przyczyna: %s
                        Zabójca: %s
                        Biom: %s
                        Świat: %s
                        Trzymał w ręce: %s
                        Miał ustawione łóżko: %s

                        Napisz śmieszny komentarz na ten temat.
                        """,
                        playerName, cause, killer, biome.name(), worldName,
                        heldItem, hasBed ? "tak" : "nie"
                );
                String threadID = thread.getUserThread("AISendFunnyDeathMessage");
                String aiMessage = assistantSendMessage.sendMessageToAI(message, threadID, "AISendFunnyDeathMessage");

                if (aiMessage != null && !aiMessage.isBlank()) {
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        Bukkit.broadcastMessage(PREFIX + aiMessage);
                    });
                }
            });
        }
    }

    private String getPlayersInWorld(World world) {
        String playersInWorld = "Ekipa towarzysząca graczowi w Dungeonie: ";

        if (world.getPlayers().size() == 1) {
            playersInWorld = "Gracz nie miał ekipy podczas wykonywania dungeona";
        } else {
            for (int i = 0; i >= world.getPlayers().size(); i++) {
                playersInWorld = playersInWorld + world.getPlayers().indexOf(i);
            }
        }
        return playersInWorld;
    }

    private void loadDeathMessages() {
        File file = new File(plugin.getDataFolder(), "deathmessages.yml");

        if (!file.exists()) {
            plugin.saveResource("deathmessages.yml", false);
        }

        deathMessagesConfig = YamlConfiguration.loadConfiguration(file);

        ConfigurationSection section = deathMessagesConfig.getConfigurationSection("customworld");
        if (section != null) {
            customWorlds = new ArrayList<>(section.getKeys(false));
        } else {
            customWorlds = new ArrayList<>();
        }
    }


}
