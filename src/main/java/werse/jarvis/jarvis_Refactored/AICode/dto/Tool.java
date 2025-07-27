package werse.jarvis.jarvis_Refactored.AICode.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Tool {
    String type;

    @JsonProperty("file_search")
    FileSearch fileSearch;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FileSearch {
        @JsonProperty("ranking_options")
        RankingOptions rankingOptions;

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class RankingOptions {
            String ranker;
            @JsonProperty("score_threshold")
            double scoreThreshold;
        }
    }
}
