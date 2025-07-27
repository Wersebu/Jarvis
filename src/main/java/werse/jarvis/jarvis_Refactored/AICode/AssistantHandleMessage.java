package werse.jarvis.jarvis_Refactored.AICode;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.AIHandleOffensiveMessage.AICheckIfMessageIsOffensive;
import werse.jarvis.jarvis_Refactored.Discord.DiscordData;
import werse.jarvis.jarvis_Refactored.FoldersData.SaveChat;

import java.util.concurrent.CompletableFuture;

public class AssistantHandleMessage {
    private final JavaPlugin plugin;
    private final SaveChat saveChat;
    private final String coloredPrefix;
    private final AICheckIfMessageIsOffensive checkIfMessageIsOffensive;
    private final DiscordData discordData;
    private final CheckIsPlayerMuted checkIsPlayerMuted;

    public AssistantHandleMessage(JavaPlugin plugin) {
        this.plugin= plugin;
        this.saveChat = new SaveChat(plugin);
        this.coloredPrefix = new AIConnect(plugin).aiGetPrefix();
        this.checkIfMessageIsOffensive = new AICheckIfMessageIsOffensive(plugin);
        this.discordData = new DiscordData(plugin);
        this.checkIsPlayerMuted = new CheckIsPlayerMuted(plugin);
    }

    public void askChatGPT(String question, String userName) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            boolean isOffensiveResult = checkIfMessageIsOffensive.checkIfMessageIsOffensive(question, userName);
            CompletableFuture<Integer> addTimeFuture = checkIsPlayerMuted.checkMute(userName);

            addTimeFuture.thenAccept(addTime -> {
                int muteTime = 15 + addTime;

                Bukkit.getScheduler().runTask(plugin, () -> {
                    if (isOffensiveResult) {
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "mute " + userName + " " + muteTime + "m");
                        discordData.discordSendMuteReport(userName, question);

                        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                            Bukkit.getServer().broadcastMessage(coloredPrefix + "Gracz " + userName + " został wciszony za używanie niepoprawnych słów\nUżyłeś słowa niezgodnego z regulaminem serwera.");
                            saveChat.saveDaylyChat("Jarvis: ", "Gracz " + userName + " został wciszony za używanie niepoprawnych słów\nUżyłeś słowa niezgodnego z regulaminem serwera.");
                        });
                    }
                });
            });
        });
    }
}
