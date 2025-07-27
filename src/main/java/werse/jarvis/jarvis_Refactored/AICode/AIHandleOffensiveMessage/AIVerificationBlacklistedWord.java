package werse.jarvis.jarvis_Refactored.AICode.AIHandleOffensiveMessage;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.AssistantSendMessage;
import werse.jarvis.jarvis_Refactored.AICode.Thread.Thread;
import werse.jarvis.jarvis_Refactored.Discord.DiscordData;
import werse.jarvis.jarvis_Refactored.logs.LogingSystem;

public class AIVerificationBlacklistedWord {

    private static final int MAX_RETRIES = 3;
    private final JavaPlugin plugin;
    private final AssistantSendMessage assistantSendMessage;
    private final BlacklistedWorlds blacklistedWorlds;
    private final DiscordData discordData;
    private final LogingSystem logingSystem;
    private final Thread thread;

    public AIVerificationBlacklistedWord(JavaPlugin plugin) {
        this.plugin = plugin;
        this.assistantSendMessage = new AssistantSendMessage(plugin);
        this.blacklistedWorlds = new BlacklistedWorlds(plugin);
        this.discordData = new DiscordData(plugin);
        this.logingSystem = new LogingSystem(plugin);
        this.thread = new Thread(plugin);
    }

    public void verificationBlacklistedWorld(String message, int retryCount) {

        if (retryCount >= MAX_RETRIES) {
            Bukkit.getLogger().warning("AI wielokrotnie odpowiedziało w niepoprawnym formacie. Przerywam próbę.");
            return;
        }

        logingSystem.logToConsole("Info","Wiadomość do AI: "
                + "Sprawdź, czy wiadomość zawiera obraźliwe słowo. Jeśli tak, odpisz tylko to słowo.");


        //String system = "Jesteś asystentem na serwerze FrytaCraft.pl Sprawdź, czy wiadomość zawiera obraźliwe słowo. Jeśli tak, odpisz tylko to słowo abyśmy mogli je zablokować Nie dodawaj dodatkowego formatowania ani interpunkcji";
        String messageToAI = "Sprawdź, czy wiadomość zawiera obraźliwe słowo. Jeśli tak, odpisz tylko to słowo abyśmy mogli je zablokować Nie dodawaj dodatkowego formatowania ani interpunkcji " + message;
        String threadID = thread.getUserThread("SelfLerningBlacklistedWorlds");

        String aiAnswer = assistantSendMessage.sendMessageToAI(messageToAI, threadID, "SelfLerningBlacklistedWorlds");

        if (aiAnswer == null || aiAnswer.isEmpty()) {
            Bukkit.getLogger().warning("AI nie odpowiedziało lub odpowiedź jest pusta.");
            return;
        }

        if (!aiAnswer.matches("^[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻ@!#$%^&*]+$")) {
            Bukkit.getLogger().warning("AI odpowiedziało w nieoczekiwanym formacie: " + aiAnswer);
            verificationBlacklistedWorld(message, retryCount + 1);
            return;
        }

        blacklistedWorlds.saveBlacklistedWords(aiAnswer);
        discordData.discordAddedBlacklistedWorld(aiAnswer);

        logingSystem.logToConsole("[Info]", "Dodano nowe zakazane słowo: " + aiAnswer);
    }
}
