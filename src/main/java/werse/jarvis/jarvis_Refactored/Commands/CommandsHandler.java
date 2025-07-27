package werse.jarvis.jarvis_Refactored.Commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.AIConnect;
import werse.jarvis.jarvis_Refactored.AICode.AssistantSendMessage;
import werse.jarvis.jarvis_Refactored.AICode.Thread.Thread;
import werse.jarvis.jarvis_Refactored.ChatGames.FastTyping;
import werse.jarvis.jarvis_Refactored.ChatGames.MathGames;
import werse.jarvis.jarvis_Refactored.GoodnesRanking.GoodnesPoints;
import werse.jarvis.jarvis_Refactored.Jarvis_Refactored;
import werse.jarvis.jarvis_Refactored.ReportSystem.ReportSystem;

import java.util.ArrayList;
import java.util.List;

public class CommandsHandler implements CommandExecutor, TabCompleter {

    private final ReloadCommand reloadCommand;
    private final String jarvisPrefix;
    private final ReportSystem reportSystem;
    private final MathGames mathGames;
    private final FastTyping fastTyping;

    public CommandsHandler(JavaPlugin plugin) {
        this.reloadCommand = new ReloadCommand(plugin);
        this.jarvisPrefix = new AIConnect(plugin).aiGetPrefix();
        this.reportSystem = new ReportSystem(plugin);
        this.mathGames = new MathGames(plugin);
        this.fastTyping = new FastTyping(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {


        Player player = (Player) sender;
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(ChatColor.RED + "Tylko gracze mogą używać tej komendy!");
                return true;
            }

            JarvisChatSessionManager.toggle(player);
        }

        if (args.length >= 1) {
            String sub = args[0].toLowerCase();

            switch (sub) {
                case "startmath":
                    if (sender.hasPermission("jarvis.op")) {
                        mathGames.startGame();
                        return true;
                    } else {
                        sender.sendMessage(jarvisPrefix + "Nie posiadasz uprawnień 'jarvis.op'");
                    }
                case "starttype":
                    if (sender.hasPermission("jarvis.op")) {
                        fastTyping.startChallenge();
                        return true;
                    } else {
                        sender.sendMessage(jarvisPrefix + "Nie posiadasz uprawnień 'jarvis.op'");
                    }
                case "reload":
                    if (sender.hasPermission("jarvis.op")) {
                        reloadCommand.reloadCommand(sender);
                        return true;
                    } else {
                        sender.sendMessage(jarvisPrefix + "Nie posiadasz uprawnień 'jarvis.op'");
                    }
                case "report":
                    if (!(sender instanceof Player)) {
                        sender.sendMessage(jarvisPrefix + "Tylko gracze mogą używać tej komendy!");
                        return true;
                    }
                    reportSystem.openReportGUI(player);
                    return true;
                case "serverversion":
                    if (sender.hasPermission("jarvis.op")) {
                        String serverVersion = Bukkit.getServer().getBukkitVersion();
                        player.sendMessage(serverVersion);
                        return true;
                    }
                case "removethread":
                    if (args.length >= 2) {
                        String targetUser = args[1];
                        if ((sender.hasPermission("jarvis.op")) && !targetUser.isEmpty()) {
                            new Thread(Jarvis_Refactored.getPlugin(Jarvis_Refactored.class)).removeUserThread(targetUser);
                            player.sendMessage(jarvisPrefix + "Skasowano wątek gracza " + targetUser);
                        } else {
                            player.sendMessage( jarvisPrefix + "Nie podano gracza do skasowania wątku");
                        }
                    } else {
                        player.sendMessage( jarvisPrefix + "Nie podano gracza do skasowania wątku");
                    }

                    return true;
                default:
                    sender.sendMessage(jarvisPrefix + "Nieznana subkomenda. Użyj: " + "\n"
                            + " /jarvis ---> Aby przełączyć w tryb rozmowy z AI" + "\n"
                            + " /jarvis report ---> Aby zgłosić gracza");
                    return true;
            }
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) { // Pierwszy argument
            completions.add("reload");
            completions.add("report");
            completions.add("startMath");
            completions.add("startType");
            completions.add("serverVersion");
            completions.add("removeThread");
        }
        return completions;
    }
}
