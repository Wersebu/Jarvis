package werse.jarvis.jarvis_Refactored.AICode;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.Thread.Thread;
import werse.jarvis.jarvis_Refactored.PlaceholderAPI.PlaceholderGet;
import werse.jarvis.jarvis_Refactored.logs.LogingSystem;

import java.util.concurrent.CompletableFuture;

public class CheckIsPlayerMuted {

    private final JavaPlugin plugin;
    private final PlaceholderGet placeholderGet;
    private final AssistantSendMessage assistantSendMessage;
    private final LogingSystem logingSystem;
    private final Thread thread;

    public CheckIsPlayerMuted(JavaPlugin plugin) {
        this.plugin = plugin;
        this.placeholderGet = new PlaceholderGet();
        this.assistantSendMessage = new AssistantSendMessage(plugin);
        this.logingSystem = new LogingSystem(plugin);
        this.thread = new Thread(plugin);
    }

    public CompletableFuture<Integer> checkMute(String userName) {
        CompletableFuture<Integer> futureResult = new CompletableFuture<>();

        Player player = Bukkit.getPlayer(userName);
        if (player == null) {
            // Gracz nie istnieje, zwracamy wartość domyślną
            futureResult.complete(0);
            return futureResult;
        }

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            String isPlayerMuted = placeholderGet.parsePlaceholders(player, "%essentials_is_muted%");
            if ("yes".equalsIgnoreCase(isPlayerMuted)) {
                String timeDurationMuteLeft = placeholderGet.parsePlaceholders(player, "%essentials_muted_time_remaining%");
                String adminInfo = "Sprawdź tą wiadomość ile czasu tam jest zwróć wynik tylko w cyfrach interesuje nas liczba minut. Przykład 14 min 37 sekund twoja odpowiedź 15 nie uzywaj interpunkcji ani nic innego tylko cyfra ";

                //String system = "Jesteś Jarvis Wirtualny Asystent SerweraFrytaCraft.pl Twoim zadaniem jest sprawdzenie wiadomości i zwrócenie ile czasu tam jest zwróć wynik tylko w cyfrach interesuje nas liczba minut. Przykład 14 min 37 sekund twoja odpowiedź 15 nie uzywaj interpunkcji ani nic innego tylko cyfra ";
                String message = "Podaj zaokrągloną liczbę minut jaka znajduje się w tej wiadomości " + timeDurationMuteLeft;
                String threadID = thread.getUserThread("AICheckMuteTime");

                String aiCheckDuration = assistantSendMessage.sendMessageToAI(message, threadID, "AICheckMuteTime");

                logingSystem.logToConsole("[Info]","AI sprawdza wiadomość: " + adminInfo + "Wartość placeholdera to: " + timeDurationMuteLeft);
                logingSystem.logToConsole("[Info]","Odpowiedź AI: " + aiCheckDuration);

                try {
                    int addTime = Integer.parseInt(aiCheckDuration.trim());
                    futureResult.complete(addTime);
                } catch (NumberFormatException e) {
                    futureResult.completeExceptionally(new IllegalArgumentException("AI response is not a valid number: " + aiCheckDuration));
                }
            } else {
                futureResult.complete(0);
            }
        });
        return futureResult;
    }
}
