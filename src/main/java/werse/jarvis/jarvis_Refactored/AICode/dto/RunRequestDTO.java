package werse.jarvis.jarvis_Refactored.AICode.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RunRequestDTO (
        @JsonProperty("assistant_id")
        String assistantId) {}
