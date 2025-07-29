package werse.jarvis.jarvis_Refactored.AICode;

import org.bukkit.plugin.java.JavaPlugin;
import werse.jarvis.jarvis_Refactored.Decorations.ColorChat;

public class AIConnect {
    private final JavaPlugin plugin;
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";
//    private static String openai_assistant_id;
//    private static String openai_assistants_url;
//    private static String openai_threads_url;
//    private static String PREFIX;
//    private final String apiKey;

    private final String OPENAI_API_KEY_NEW;
    private final String openai_assistant_id_new;
    private final String openai_assistants_url_new;
    private final String openai_threads_url_new;
    private final String PREFIX_NEW;
    private final Boolean logs_new;
    private final Boolean antySpam_new;
    private final String message_to_player_antyspam;
    private final String player_message_AI_Talk;
    private final String admin_message_AI_Talk;
    private final Boolean loop_all_online_players_inventory;
    private final Boolean loop_all_online_players_active_effects;
    private final Boolean ai_ping_enabled;
    private final String ai_ping;

    public AIConnect(JavaPlugin plugin) {
        this.plugin = plugin;
//        this.apiKey = plugin.getConfig().getString("OPENAI_API_KEY");
//        this.PREFIX = plugin.getConfig().getString("PREFIX");
//        this.openai_assistant_id = plugin.getConfig().getString("openai_assistant_id");
//        this.openai_assistants_url = plugin.getConfig().getString("openai_assistants_url");
//        this.openai_threads_url = plugin.getConfig().getString("openai_threads_url");

        this.OPENAI_API_KEY_NEW = plugin.getConfig().getString("ai_models.openAI.OPENAI_API_KEY");
        this.openai_assistant_id_new = plugin.getConfig().getString("ai_models.openAI.openai_assistant_id");
        this.openai_assistants_url_new = plugin.getConfig().getString("ai_models.openAI.openai_assistants_url");
        this.openai_threads_url_new = plugin.getConfig().getString("ai_models.openAI.openai_threads_url");
        this.PREFIX_NEW = plugin.getConfig().getString("general.PREFIX");
        this.logs_new = plugin.getConfig().getBoolean("general.logs");
        this.antySpam_new = plugin.getConfig().getBoolean("general.antySpam.enabled");
        this.message_to_player_antyspam = plugin.getConfig().getString("general.antySpam.message_to_player");
        this.player_message_AI_Talk = plugin.getConfig().getString("ai_chat.player.player_message");
        this.admin_message_AI_Talk = plugin.getConfig().getString("ai_chat.admin.admin_message");
        this.loop_all_online_players_inventory = plugin.getConfig().getBoolean("ai_chat.admin.loop_all_online_players_inventory");
        this.loop_all_online_players_active_effects = plugin.getConfig().getBoolean("ai_chat.admin.loop_all_online_players_active_effects");
        this.ai_ping_enabled = plugin.getConfig().getBoolean("ai_chat.ai_ping.enabled");
        this.ai_ping = plugin.getConfig().getString("ai_chat.ai_ping.ping");
    }


//    public String aiGetUrl() {
//        return OPENAI_API_URL;
//    }
//
//    public String aiGetAPIKey() {
//        return apiKey;
//    }
//
//    public String aiGetAssistantID() {
//        return openai_assistant_id;
//    }
//
//    public String aiGetAssistantURL() {
//        return openai_assistants_url;
//    }
//
//    public String aiGetThreadsURL() {
//        return openai_threads_url;
//    }

//    public String aiGetPrefix() {
//        return ColorChat.applyColors(PREFIX);
//    }

    public String aiGetNewAPIKey() {
        return OPENAI_API_KEY_NEW;
    }

    public String openai_assistant_id_new() {
        return openai_assistant_id_new;
    }

    public String openai_assistants_url_new() {
        return openai_assistants_url_new;
    }

    public String openai_threads_url_new() {
        return openai_threads_url_new;
    }

    public String PREFIX_NEW() {
        return ColorChat.applyColors(PREFIX_NEW);
    }

    public Boolean logs_new() {
        return logs_new;
    }

    public Boolean antySpam_new() {
        return antySpam_new;
    }

    public String message_to_player_antyspam() {
        return message_to_player_antyspam;
    }

    public String player_message_AI_Talk() {
        return ColorChat.applyColors(player_message_AI_Talk);
    }

    public String admin_message_AI_Talk() {
        return admin_message_AI_Talk;
    }

    public Boolean loop_all_online_players_inventory() {
        return loop_all_online_players_inventory;
    }

    public Boolean loop_all_online_players_active_effects() {
        return loop_all_online_players_active_effects;
    }

    public Boolean ai_ping_enabled() {
        return ai_ping_enabled;
    }

    public String ai_ping() {
        return ai_ping;
    }
}
