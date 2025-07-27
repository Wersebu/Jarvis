package werse.jarvis.jarvis_Refactored.AICode;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.AICode.dto.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class AssistantAIClient {
    private final String assistantsUrl;
    private final String threadsUrl;
    private final String apiKey;
    private final AIConnect aiConnect;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private static final String SLASH = "/";

    public AssistantAIClient(JavaPlugin plugin) {
        this.aiConnect = new AIConnect(plugin);
        this.apiKey = aiConnect.aiGetAPIKey();
        this.assistantsUrl = aiConnect.aiGetAssistantURL();
        this.threadsUrl = aiConnect.aiGetThreadsURL();
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    private String post(String url, Object body) throws Exception {
        String jsonBody = objectMapper.writeValueAsString(body);

        HttpRequest request = getRequestWithHeaders(url).POST(HttpRequest.BodyPublishers.ofString(jsonBody)).build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        //System.out.println("POST " + url + " status " + response.statusCode());
        return response.body();
    }

    public ThreadResponseDTO createThread() throws Exception {
        String response = post(threadsUrl, "");
        return objectMapper.readValue(response, ThreadResponseDTO.class);
    }

    public void sendMessage(String threadId, String role, String content) throws Exception {
        String url = threadsUrl + SLASH + threadId + "/messages";
        MessageDTO dto = new MessageDTO(role, content);

        String response = post(url, dto);
        objectMapper.readValue(response, MessageResponseDTO.class);
    }

    public RunResponseDTO runMessage(String threadId, String assistantId) throws Exception {
        String url = threadsUrl + SLASH + threadId + "/runs";
        RunRequestDTO dto = new RunRequestDTO(assistantId);

        String response = post(url, dto);

        //System.out.println("Response body for /runs: " + response); // Debug
        return objectMapper.readValue(response, RunResponseDTO.class);
    }


    public RunResponseDTO getRunStatus(String threadId, String runId) throws Exception {
        String url = threadsUrl + SLASH + threadId + "/runs/" + runId;

        HttpRequest request = getRequestWithHeaders(url).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        return objectMapper.readValue(response.body(), RunResponseDTO.class);
    }

    private HttpRequest.Builder getRequestWithHeaders(String url) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + apiKey)
                .header("OpenAI-Beta", "assistants=v2") // Dodano dla v2
                .header("Content-Type", "application/json");
    }


    public MessagesListResponseDTO getMessages(String threadId) throws Exception {
        String url = threadsUrl + SLASH + threadId + "/messages";

        HttpRequest request = getRequestWithHeaders(url).GET().build();
        //System.out.println("Threads link for manual verification of requests: " + url);
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        return objectMapper.readValue(response.body(), MessagesListResponseDTO.class);
    }

    public AssistantResponseDTO getAssistantById(String assistantId) throws Exception {
        String url = assistantsUrl + SLASH + assistantId;

        HttpRequest request = getRequestWithHeaders(url).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        //System.out.println("GET " + url + " status " + response.statusCode());
        return objectMapper.readValue(response.body(), AssistantResponseDTO.class);
    }
}
