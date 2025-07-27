package werse.jarvis.jarvis_Refactored.ReportSystem;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.AIConnect;
import werse.jarvis.jarvis_Refactored.Discord.DiscordData;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class ReportSystem implements Listener {
    private final JavaPlugin plugin;
    private final AIConnect aiConnect;
    private final DiscordData discordData;

    private final String jarvisPrefix;
    private final String pathToDataFolder = "ReportedPlayers";
    private final String pathToDataFile;
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private static final HashMap<UUID, String> reportedPlayerMap = new HashMap<>();
    private static final HashMap<UUID, String> reportReasonMap = new HashMap<>();
    private static final HashMap<UUID, String> playerStateMap = new HashMap<>();
    private final HashMap<String, ReportData> reportMap = new HashMap<>();

    public ReportSystem(JavaPlugin plugin) {
        this.plugin = plugin;
        this.aiConnect = new AIConnect(plugin);
        this.discordData = new DiscordData(plugin);
        this.jarvisPrefix = aiConnect.aiGetPrefix();
        this.pathToDataFile = plugin.getDataFolder().getPath() + File.separator + pathToDataFolder + File.separator + "ReportsCounter.txt";
        initializeDataFolder();
        loadReportsFromFile();
    }

    public static HashMap<UUID, String> getplayerStateMap() {
        return playerStateMap;
    }

    public static HashMap<UUID, String> getreportedPlayerMap() {
        return reportedPlayerMap;
    }

    public static HashMap<UUID, String> getreportReasonMap() {
        return reportReasonMap;
    }

    public void openReportGUI(Player player) {
        Inventory gui = Bukkit.createInventory(player, 9, ChatColor.RED + "Zgłoś Gracza");
        ItemStack playerHead = createItem(Material.PLAYER_HEAD, ChatColor.GOLD + "Podaj nazwę gracza", null);
        ItemStack paper = createItem(Material.PAPER, ChatColor.YELLOW + "Wpisz powód zgłoszenia", null);
        ItemStack tnt = createItem(Material.TNT, ChatColor.RED + "Zresetuj okno", null);
        ItemStack diamond = createItem(Material.DIAMOND, ChatColor.GREEN + "Wyślij zgłoszenie", null);

        gui.setItem(0, playerHead);
        gui.setItem(1, paper);
        gui.setItem(3, tnt);
        gui.setItem(8, diamond);

        player.openInventory(gui);
    }

    public ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore != null) {
                meta.setLore(lore);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    public void saveDataReportPlayer(String userName, String reportedPlayer, String reportReason) {
        reportIntData(reportedPlayer);
        int timesOfReports = getReportCount(reportedPlayer);
        discordData.discordSendReport(userName, reportedPlayer, reportReason, timesOfReports);
        Bukkit.getLogger().info("Zgłoszenie od " + userName + ": Gracz - " + reportedPlayer + ", Powód - " + reportReason);
    }

    private void initializeDataFolder() {
        File dataFolder = new File(plugin.getDataFolder(), pathToDataFolder);
        File dataFile = new File(pathToDataFile);

        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static class ReportData {
        int count;
        String lastReportedDate;

        ReportData(int count, String lastReportedDate) {
            this.count = count;
            this.lastReportedDate = lastReportedDate;
        }

        @Override
        public String toString() {
            return count + ", " + lastReportedDate;
        }
    }

    private void loadReportsFromFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(pathToDataFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(": ");
                if (parts.length == 2) {
                    String playerName = parts[0];
                    String[] values = parts[1].split(", ");
                    if (values.length == 2) {
                        int reportCount = Integer.parseInt(values[0]);
                        String lastReportedDate = values[1];
                        reportMap.put(playerName, new ReportData(reportCount, lastReportedDate));
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void reportIntData(String userName) {
        LocalDateTime now = LocalDateTime.now();
        String currentDate = now.format(dateTimeFormatter);

        ReportData reportData = reportMap.getOrDefault(userName, new ReportData(0, currentDate));
        reportData.count++;
        reportData.lastReportedDate = currentDate;

        reportMap.put(userName, reportData);
        saveReportsToFile();
    }

    private void saveReportsToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(pathToDataFile))) {
            for (HashMap.Entry<String, ReportData> entry : reportMap.entrySet()) {
                writer.write(entry.getKey() + ": " + entry.getValue());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public int getReportCount(String userName) {
        return reportMap.getOrDefault(userName, new ReportData(0, "Brak zgłoszeń")).count;
    }

    public String getLastReportDate(String userName) {
        return reportMap.getOrDefault(userName, new ReportData(0, "Brak zgłoszeń")).lastReportedDate;
    }

    public void reopenReportGUI(Player player) {
        HashMap<UUID, String> reportedPlayerMap = ReportSystem.getreportedPlayerMap();
        HashMap<UUID, String> reportReasonMap = ReportSystem.getreportReasonMap();

        Inventory gui = Bukkit.createInventory(player, 9, ChatColor.RED + "Zgłoś Gracza");

        String reportedPlayer = reportedPlayerMap.get(player.getUniqueId());
        String reportReason = reportReasonMap.get(player.getUniqueId());

        List<String> playerHeadLore = new ArrayList<>();

        if (reportedPlayer != null) playerHeadLore.add(ChatColor.GRAY + "Zgłaszany: " + reportedPlayer);
        ItemStack playerHead = createItem(Material.PLAYER_HEAD, ChatColor.GOLD + "Podaj nazwę gracza", playerHeadLore);

        List<String> paperLore = new ArrayList<>();

        if (reportReason != null) paperLore.add(ChatColor.GRAY + "Powód: " + reportReason);
        ItemStack paper = createItem(Material.PAPER, ChatColor.YELLOW + "Wpisz powód zgłoszenia", paperLore);

        ItemStack tnt = createItem(Material.TNT, ChatColor.RED + "Zresetuj okno", null);
        ItemStack diamond = createItem(Material.DIAMOND, ChatColor.GREEN + "Wyślij zgłoszenie", null);

        gui.setItem(0, playerHead);
        gui.setItem(1, paper);
        gui.setItem(3, tnt);
        gui.setItem(8, diamond);

        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        HashMap<UUID, String> playerStateMap = ReportSystem.getplayerStateMap();
        HashMap<UUID, String> reportedPlayerMap = ReportSystem.getreportedPlayerMap();
        HashMap<UUID, String> reportReasonMap = ReportSystem.getreportReasonMap();

        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();

        if (event.getView().getTitle().equals(ChatColor.RED + "Zgłoś Gracza")) {
            event.setCancelled(true);

            int slot = event.getSlot();
            switch (slot) {
                case 0:
                    playerStateMap.put(player.getUniqueId(), "nazwa");
                    player.closeInventory();
                    player.sendMessage(jarvisPrefix + "Podaj nazwę gracza na czacie:");
                    break;
                case 1:
                    playerStateMap.put(player.getUniqueId(), "powód");
                    player.closeInventory();
                    player.sendMessage(jarvisPrefix + "Podaj powód zgłoszenia na czacie:");
                    break;
                case 3:
                    reportedPlayerMap.remove(player.getUniqueId());
                    reportReasonMap.remove(player.getUniqueId());
                    player.sendMessage(jarvisPrefix + "Zresetowano zgłoszenie.");
                    openReportGUI(player);
                    break;
                case 8:
                    String reportedPlayer = reportedPlayerMap.get(player.getUniqueId());
                    String reportReason = reportReasonMap.get(player.getUniqueId());
                    if (reportedPlayer == null || reportReason == null) {
                        player.sendMessage(jarvisPrefix + "Nie wypełniłeś wszystkich pól zgłoszenia!");
                    } else {
                        saveDataReportPlayer(player.getName(), reportedPlayer, reportReason);
                        player.sendMessage(jarvisPrefix + "Zgłoszenie zostało wysłane!");
                        player.closeInventory();
                    }
                    break;
            }
        }
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        HashMap<UUID, String> playerStateMap = ReportSystem.getplayerStateMap();
        HashMap<UUID, String> reportedPlayerMap = ReportSystem.getreportedPlayerMap();
        HashMap<UUID, String> reportReasonMap = ReportSystem.getreportReasonMap();

        Player player = event.getPlayer();
        UUID playerUUID = player.getUniqueId();

        if (playerStateMap.containsKey(playerUUID)) {
            event.setCancelled(true);

            String state = playerStateMap.get(playerUUID);

            if (state.equals("nazwa")) {
                reportedPlayerMap.put(playerUUID, event.getMessage());
                player.sendMessage(jarvisPrefix + "Zgłosiłeś gracza: " + event.getMessage());
            } else if (state.equals("powód")) {
                reportReasonMap.put(playerUUID, event.getMessage());
                player.sendMessage(jarvisPrefix + "Powód zgłoszenia: " + event.getMessage());
            }

            playerStateMap.remove(playerUUID);
            Bukkit.getScheduler().runTask(plugin, () -> reopenReportGUI(player));
        }
    }
}
