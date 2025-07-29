package werse.jarvis.jarvis_Refactored.AICode;

import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.dto.AssistantResponseDTO;
import werse.jarvis.jarvis_Refactored.AICode.dto.MessagesListResponseDTO;
import werse.jarvis.jarvis_Refactored.AICode.dto.RunResponseDTO;
import werse.jarvis.jarvis_Refactored.AICode.dto.ThreadResponseDTO;
import werse.jarvis.jarvis_Refactored.logs.LogingSystem;
import werse.jarvis.jarvis_Refactored.AICode.Thread.Thread;

import java.util.List;
import java.util.Optional;

import static java.lang.Thread.sleep;

public class AssistantSendMessage {
    private final JavaPlugin plugin;
    private final AssistantAIClient assistantAIClient;
    private final String existingAssistantId;
    private final LogingSystem logingSystem;
    private final Thread userThread;

    public AssistantSendMessage(JavaPlugin plugin) {
        this.plugin = plugin;
        this.assistantAIClient = new AssistantAIClient(plugin);
        this.existingAssistantId = new AIConnect(plugin).openai_assistant_id_new();
        this.logingSystem = new LogingSystem(plugin);
        this.userThread = new Thread(plugin);
    }

    public String sendMessageToAI(String userMessage, String threadId, String user) {
        long DELAY = 1;

        logingSystem.logToConsole("[Info]", "Wywołano metode sendMessageToAI z argumentami: \n"
                + "userMessage: " + userMessage
                + "threadId: " + threadId);

        String threadID = threadId;
        AssistantResponseDTO assistant = null;
        String assistantResponse = null;

        if (existingAssistantId != null && !existingAssistantId.isEmpty()) {
            try {

                assistant = assistantAIClient.getAssistantById(existingAssistantId);

                logingSystem.logToConsole("[Info]", "Wywołanie do asystenta: " + existingAssistantId);

                if (threadID == null || threadID.isEmpty()) {

                    logingSystem.logToConsole("[Info]", "Brak podanego ID wątku tworzenie nowego wątku");

                    ThreadResponseDTO thread = assistantAIClient.createThread();
                    threadID = thread.id();
                    logingSystem.logToConsole("[Info]", "Utworzono nowy wątek threadID: " + threadID);
                    userThread.createNewThread(user, threadID);
                }

                assistantAIClient.sendMessage(threadID, "user", userMessage);
                logingSystem.logToConsole("[Info]", "Wysłano nową wiadomość do AI userMessage: " + userMessage);
                RunResponseDTO run = assistantAIClient.runMessage(threadID, assistant.id());
                waitUntilRunIsFinished(assistantAIClient, threadID, run, DELAY);
                MessagesListResponseDTO allResponses = assistantAIClient.getMessages(threadID);
                assistantResponse = extractAssistantResponse(allResponses);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        return assistantResponse;
    }

    private void waitUntilRunIsFinished(AssistantAIClient client, String thread, RunResponseDTO run, long DELAY) throws InterruptedException {
        while (!isRunDone(client, thread, run.id())) {
            logingSystem.logToConsole("[Info]", "Oczekiwanie na odpowiedź AI");
            sleep(DELAY * 500);

        }
    }

    private static boolean isRunDone(AssistantAIClient client, String threadId, String runId) {
        int maxAttempts = 5;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                RunResponseDTO status = client.getRunStatus(threadId, runId);
                return isRunStateFinal(status);
            } catch (Exception e) {
                if (attempt == maxAttempts) {
                    e.printStackTrace();
                    return false;
                }
                try { sleep(1000); } catch (InterruptedException ie) {}
            }
        }
        return false;
    }

    private static boolean isRunStateFinal(RunResponseDTO runResponseDTO) {
        List<String> finalStates = List.of("cancelled", "failed", "completed", "expired"); //I consider these states as final
        String runStatus = Optional.of(runResponseDTO).map(RunResponseDTO::status).orElse("unknown").toLowerCase();
        return finalStates.contains(runStatus);
    }

    private static String extractAssistantResponse(MessagesListResponseDTO messages) {
        // Pobieramy wiadomość od asystenta
        String response = messages.data().stream()
                .filter(msg -> "assistant".equals(msg.role()))
                .map(msg -> msg.content().get(0).text().value()) // Pobieramy treść wiadomości
                .findFirst()
                .orElse("No response from assistant");

        // Usuwamy niechciane fragmenty, np. źródła lub inne metadane
        response = response.replaceAll("【.*?†source】", ""); // Usuwa wszystko w formacie 【...†source】
        response = response.trim(); // Usuwa ewentualne białe znaki na początku/końcu odpowiedzi

        String convertedRespond = glyphHandler(response);

        return convertedRespond;
    }

    private static String glyphHandler(String message) {
        int start = message.indexOf("<glyph:");
        if (start == -1) return message;

        int end = message.indexOf(">", start);
        if (end == -1) return message;

        String glyphTag = message.substring(start, end + 1); // np. <glyph:siekiera>

        String before = message.substring(0, start);
        String after = message.substring(end + 1);

        StringBuilder builder = new StringBuilder();
        builder.append(before.trim());
        builder.append(" \n");
        builder.append("  \n");
        builder.append("   \n");
        builder.append("    \n");
        builder.append("      \n");
        builder.append(glyphTag);
        builder.append("     \n");
        builder.append("      \n");
        builder.append("      \n");
        builder.append(after.trim());

        return builder.toString();
    }

}
