package werse.jarvis.jarvis_Refactored.Decorations;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.AIConnect;
import werse.jarvis.jarvis_Refactored.AICode.AssistantSendMessage;
import werse.jarvis.jarvis_Refactored.AICode.Thread.Thread;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ServerStartAIWelcome {

    private final AssistantSendMessage assistantSendMessage;
    private final Thread thread;
    private final JavaPlugin plugin;
    private final AIConnect aiConnect;
    private final String prefix;

    public ServerStartAIWelcome(JavaPlugin plugin) {
        this.assistantSendMessage = new AssistantSendMessage(plugin);
        this.thread = new Thread(plugin);
        this.plugin = plugin;
        this.aiConnect = new AIConnect(plugin);
        this.prefix = aiConnect.PREFIX_NEW();
    }

    public void aiWelcomeOnRestart() {

        LocalDateTime localDateTime = LocalDateTime.now();
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String accualDate = localDateTime.format(dateTimeFormatter);

        String system = "Jesteś Jarvis Wirtualny asystent serwera FrytaCraft.pl " +
                "Twoim zadaniem jest poinformowanie graczy że serwer się uruchomił dostarczymy ci informacje kiedy to nastąpiło i kiedy był ostatnio włączony. " +
                "Jeśli trwało to ponad 26h dodaj coś śmiesznego w stylu 'Witajcie po przerwie'. " +
                "Jeśli dłużej oczywiście mozesz dodać ze trwało to ileś tam. " +
                "Oczywiście odnoś aktualną datę i godzinę do poprzedniego uruchomienia " +
                "Jeśli od ostatniego resetu mineło ok. 24H to normalny codzienny reset serwera";

        String message = "Powitaj graczy po przerwie napisz ile czasu mineło od ostatniego resetu aktualny czas to" + accualDate;
        String user = "aiWelcomeOnRestart";
        String threadID = thread.getUserThread(user);

        String aiWelcome = assistantSendMessage.sendMessageToAI(message, threadID, user);

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            Bukkit.broadcastMessage(prefix + aiWelcome);
        });
    }
}
