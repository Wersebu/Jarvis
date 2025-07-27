package werse.jarvis.jarvis_Refactored.AICode;

import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.Decorations.ColorChat;

public class AIConnect {
    private final JavaPlugin plugin;
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";
    private static String openai_assistant_id;
    private static String openai_assistants_url;
    private static String openai_threads_url;
    private static String PREFIX;
    private final String apiKey;

    public AIConnect(JavaPlugin plugin) {
        this.plugin = plugin;
        this.apiKey = plugin.getConfig().getString("OPENAI_API_KEY");
        this.PREFIX = plugin.getConfig().getString("PREFIX");
        this.openai_assistant_id = plugin.getConfig().getString("openai_assistant_id");
        this.openai_assistants_url = plugin.getConfig().getString("openai_assistants_url");
        this.openai_threads_url = plugin.getConfig().getString("openai_threads_url");

    }


    public String aiGetUrl() {
        return OPENAI_API_URL;
    }

    public String aiGetAPIKey() {
        return apiKey;
    }

    public String aiGetAssistantID() {
        return openai_assistant_id;
    }

    public String aiGetAssistantURL() {
        return openai_assistants_url;
    }

    public String aiGetThreadsURL() {
        return openai_threads_url;
    }

    public String aiGetPrefix() {
        return ColorChat.applyColors(PREFIX);
    }
}
