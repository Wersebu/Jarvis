package werse.jarvis.jarvis_Refactored.Commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.AIConnect;
import werse.jarvis.jarvis_Refactored.PlaceholderAPI.PlaceholderGet;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class FormattedInventory {

    private final PlaceholderGet placeholderGet;
    private final AIConnect aiConnect;
    private final Boolean loop_all_online_players_inventory;
    private final Boolean loop_all_online_players_active_effects;

    public FormattedInventory(JavaPlugin plugin) {
        this.placeholderGet = new PlaceholderGet();
        this.aiConnect = new AIConnect(plugin);
        this.loop_all_online_players_inventory = aiConnect.loop_all_online_players_inventory();
        this.loop_all_online_players_active_effects = aiConnect.loop_all_online_players_active_effects();
    }


    public String getFormattedInventory(org.bukkit.inventory.PlayerInventory inventory) {
        StringBuilder inventoryDescription = new StringBuilder();

        for (ItemStack item : inventory.getContents()) {


            if (item == null || item.getType().isAir()) continue;

            ItemMeta meta = item.getItemMeta();

            inventoryDescription.append(item.getAmount()).append("x ").append(item.getType().toString());

            if (meta != null) {
                if (meta.hasCustomModelData()) {
                    inventoryDescription.append(" | CustomModelData: ").append(meta.getCustomModelData());
                }

                if (meta.hasDisplayName()) {
                    inventoryDescription.append(" | Nazwa: ").append(ChatColor.stripColor(meta.getDisplayName()));
                }

                if (meta.hasLore()) {
                    List<String> lore = meta.getLore();
                    String plainLore = lore.stream()
                            .map(ChatColor::stripColor)
                            .collect(Collectors.joining(" | "));

                    inventoryDescription.append(" | Opis: ").append(plainLore);
                }
            }

            inventoryDescription.append("\n");
        }

        if (inventoryDescription.length() > 2) {
            inventoryDescription.setLength(inventoryDescription.length() - 2);
        } else {
            inventoryDescription.append("Brak przedmiotów");
        }

        return inventoryDescription.toString();
    }

    public String getAllOnlinePlayers() {
        HashMap<String, String> onlinePlayers = new HashMap<>();

        for (Player player : Bukkit.getOnlinePlayers()) {
            String vaultBalance = "Missing plugin Valut";
            String isPlayerMuted = "Missing plugin Essentials";
            String tokenAmout = "Missing plugin WerseTokens";
            String clientType = "Missing plugin Vulcan";
            String timeRemandinguMute = "Missing plugin Essentials";
            String valuesOfEffects = player.getActivePotionEffects().toString();
            String firstJoinDate = placeholderGet.parsePlaceholders(player, "%player_first_join_date%");

            if (Bukkit.getServer().getPluginManager().isPluginEnabled("Vulcan")) {
                clientType = placeholderGet.parsePlaceholders(player, "%vulcan_client_brand%");
            }

            if (Bukkit.getServer().getPluginManager().isPluginEnabled("Vault")) {
                vaultBalance = placeholderGet.parsePlaceholders(player, "%vault_eco_balance_formatted%");
            }

            if (Bukkit.getServer().getPluginManager().isPluginEnabled("Essentials")) {
                isPlayerMuted = placeholderGet.parsePlaceholders(player, "%essentials_is_muted%");
                if (isPlayerMuted.equals("yes")) {
                    timeRemandinguMute = placeholderGet.parsePlaceholders(player, "%essentials_muted_time_remaining%");
                } else {
                    timeRemandinguMute = "Player is muted";
                }
            }

            if (Bukkit.getServer().getPluginManager().isPluginEnabled("WerseTokens")) {
                tokenAmout = placeholderGet.parsePlaceholders(player, "%wersetokens_amount%");
            }


            String isPlayerOP = placeholderGet.parsePlaceholders(player, "%player_is_op%");
            String playerPing = String.valueOf(player.getPing());


            String inventory = " ";
            if (loop_all_online_players_inventory){
                inventory = getFormattedInventory(player.getInventory());
            } else {
                inventory = "User needs to enable loop_all_online_players_inventory in config.yml to give AI list of users inventories";
            }

            String activeEffects = " ";
            if (loop_all_online_players_inventory){
                activeEffects = valuesOfEffects;
            } else {
                activeEffects = "User needs to enable loop_all_online_players_active_effects in config.yml to give AI list of active effects per player";
            }


            onlinePlayers.put(player.getName(), "Poziom: " + player.getLevel()
                    + " Inventory: " + inventory
                    + " Data pierwszego połączenia: " + firstJoinDate
                    + " Świat w jakim gracz się znajduje:" + player.getWorld()
                    + " Kordynaty lokalizacji gracza: X=" + player.getLocation().getBlockX()
                    + " , Y=" + player.getLocation().getBlockY()
                    + " , Z=" + player.getLocation().getBlockZ()
                    + " Stan konta $: " + vaultBalance
                    + " Stan konta Tokenów (waluta premium) " + tokenAmout
                    + " Czy gracz jest wyciszony: " + isPlayerMuted
                    + " Jeśli wyciszony to ile czasu pozostało do odciszenia: " + timeRemandinguMute
                    + " Czy gracz jest OPem (adminem): " + isPlayerOP
                    + " Aktualne aktywne efekty gracza: " + activeEffects
                    + " Ping Gracza: " + playerPing
                    + " Rodzaj klienta minecraft: " + clientType);

        }
        return String.valueOf(onlinePlayers);
    }
}
