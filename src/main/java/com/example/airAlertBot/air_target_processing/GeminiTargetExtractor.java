package com.example.airAlertBot.air_target_processing;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

import static com.example.airAlertBot.enums.ObjectType.*;

@Service
public class GeminiTargetExtractor {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent";

    private static final Map<String, Object> RESPONSE_SCHEMA = Map.of(
            "type", "OBJECT",
            "properties", Map.of(
                    "isRelevant", Map.of("type", "BOOLEAN"),
                    "threats", Map.of(
                            "type", "ARRAY",
                            "items", Map.of(
                                    "type", "OBJECT",
                                    "properties", Map.of(
                                            "objectType", Map.of(
                                                    "type", "STRING",
                                                    "enum", List.of(DRONES, JET_DRONES, MISSILES, BALLISTICS_MISSILES, BANDEROL, UNKNOWN)
                                            ),
                                            "origin", Map.of("type", "STRING", "nullable", true),
                                            "passingLocation", Map.of("type", "STRING", "nullable", true),
                                            "destination", Map.of("type", "STRING", "nullable", true),
                                            "directionDetail", Map.of("type", "STRING", "nullable", true)
                                    ),
                                    "required", List.of("objectType")
                            )
                    )
            ),
            "required", List.of("isRelevant", "threats")
    );

    public GeminiTargetExtractor(@Value("${gemini.api.key}") String apiKey){
        this.restClient = RestClient.create();
        this.objectMapper = new ObjectMapper();
        this.apiKey = apiKey;
    }

    public 

}
