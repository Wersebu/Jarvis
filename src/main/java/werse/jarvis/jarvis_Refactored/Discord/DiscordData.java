package werse.jarvis.jarvis_Refactored.Discord;

import org.bukkit.plugin.java.JavaPlugin;

public class DiscordData {

    private final JavaPlugin plugin;
    private final DiscordSendEmbeld discordSendEmbeld;
    private static String webHookReport;
    private static String webHookInfo;
    private static String discordWebHookURLBanedWorldsUpdate;
    private static Boolean discordReports;

    public DiscordData(JavaPlugin plugin) {
        this.plugin = plugin;
        this.discordSendEmbeld = new DiscordSendEmbeld(plugin);
        this.webHookReport = plugin.getConfig().getString("discordWEBHOOK_URL");
        this.webHookInfo = plugin.getConfig().getString("discordWEBHOOK_URLMute");
        this.discordWebHookURLBanedWorldsUpdate = plugin.getConfig().getString("discordWEBHOOK_URLBanedWorldsUpdate");
        this.discordReports = plugin.getConfig().getBoolean("discordReports", true);
    }

    public void discordSendMuteReport(String user, String message) {
        int color = 16437008;
        discordSendEmbeld.sendEmbeld("Muted", message, color, user, " ", 0, webHookInfo);
    }

    public void discordSendReport(String user, String reportedUser, String reason, int timesOfReports) {

        int color;
        if (timesOfReports == 0) {
            color = 15007744; // Żółty
        } else if (timesOfReports >= 1 && timesOfReports <= 3) {
            color = 16437008; // Pomarańczowy
        } else if (timesOfReports >= 4 && timesOfReports <= 9) {
            color = 16733440; // Ciemny pomarańczowy
        } else {
            color = 16711680; // Czerwony
        }

        discordSendEmbeld.sendEmbeld("ReportedUser", reason, color, user, reportedUser, timesOfReports, webHookReport);
    }

    public void discordAddedBlacklistedWorld(String message) {
        int color = 5763719;
        discordSendEmbeld.sendEmbeld("BlackListedWorld", message, color, " ", " ", 0, discordWebHookURLBanedWorldsUpdate);
    }
}
