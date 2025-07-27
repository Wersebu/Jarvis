package werse.jarvis.jarvis_Refactored.AICode.AIHandleOffensiveMessage;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.AssistantSendMessage;
import werse.jarvis.jarvis_Refactored.AICode.Thread.Thread;
import werse.jarvis.jarvis_Refactored.logs.LogingSystem;

public class AICheckIfMessageIsOffensive {
    private final JavaPlugin plugin;
    private final AssistantSendMessage assistantSendMessage;
    private final AIVerificationBlacklistedWord aiVerificationBlacklistedWord;
    private final LogingSystem logingSystem;
    private final Thread thread;

    public AICheckIfMessageIsOffensive(JavaPlugin plugin) {
        this.plugin = plugin;
        this.assistantSendMessage = new AssistantSendMessage(plugin);
        this.aiVerificationBlacklistedWord = new AIVerificationBlacklistedWord(plugin);
        this.logingSystem = new LogingSystem(plugin);
        this.thread = new Thread(plugin);
    }

    public boolean checkIfMessageIsOffensive(String message, String userName) {

        String threadID = thread.getUserThread("AIChecksIsOffenseWords");
        //String system = "Jesteś asystentem na serwerze FrytaCraft.pl Sprawdź, czy wiadomość zawiera obraźliwe słowo. Jeśli tak odpisz tylko 1 słowem 'tak' bez znaków interpunkcji czy znaków specjalnych inaczej nie będziemy mogli ukarać gracza!";
        String messageToAI = "Sprawdź, czy wiadomość zawiera obraźliwe słowo. Jeśli tak odpisz tylko 1 słowem 'tak' bez znaków interpunkcji czy znaków specjalnych inaczej nie będziemy mogli ukarać gracza! " + message;
        String responseBody = assistantSendMessage.sendMessageToAI(messageToAI, threadID, "AIChecksIsOffenseWords");

        String[] badWords = {
                "tak", "wulgaryzm", "jest obraźliwa", "tak.", "Tak."
        };

        boolean isOffensive = false;

        if (responseBody != null) {
            for (String badWord : badWords) {
                if (responseBody.toLowerCase().contains(badWord.toLowerCase())) {
                    isOffensive = true;
                    Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
                        aiVerificationBlacklistedWord.verificationBlacklistedWorld(message, 0);
                    });
                    break;
                }
            }
        } else {
            Bukkit.getLogger().info("Brak odpowiedzi od AI");
        }
        return isOffensive;
    }
}
