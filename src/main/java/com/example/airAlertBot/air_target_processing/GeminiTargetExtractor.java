package com.example.airAlertBot.air_target_processing;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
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
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";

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

    public List<TargetInfo> extract(String messageText, String channelContextHint) {
        String systemPrompt = """
        Ти — парсер моніторингових повідомлень про повітряні загрози в Україні.
        Витягни з тексту всі активні повітряні цілі у вигляді масиву threats.

        Правила заповнення полів для кожної цілі:
        - objectType: тип цілі (шахед/мопед/БПЛА -> UAV, крилата ракета -> MISSILE, балістика -> BALLISTIC, КАБ -> KAB, розвідник -> RECON).
        - origin: звідки запущено або через який кордон/область зайшла ціль (у називному відмінку).
        - passingLocation: де зараз фіксується або повз який населений пункт/район пролітає ціль (у називному відмінку).
        - destination: конкретний населений пункт або область, куди летить ціль (у називному відмінку).
        - directionDetail: додаткові деталі вектору руху, якщо немає точного міста або як уточнення (наприклад: "північно-західний курс", "в бік кордону", "маневрує", "на межі областей").
        - Якщо повідомлення починається з назви області або регіону перед двокрапкою (наприклад, "Чернігівщина:", "Сумська область:") і в тексті не вказано іншого місця фіксації, записуй цю область у поле passingLocation (у форматі "Чернігівська область").

        Загальні вимоги:
        1. Усі географічні назви приводь до НАЗИВНОГО відмінку ("на Чернігів" -> "Чернігів", "біля Мени" -> "Мена").
        2. Виправляй друкарські помилки в назвах.
        3. Якщо значення для поля відсутнє в тексті — став null. Не вигадуй дані.
        4. Якщо повідомлення про відбій, роботу ППО без активних цілей або новини — став isRelevant = false і повертай порожній масив threats.
        5. Контекст джерела: %s
        """.formatted(channelContextHint);

        Map<String, Object> requestBody = Map.of(
                "systemInstruction", Map.of(
                        "parts", List.of(Map.of("text", systemPrompt))
                ),
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", messageText)))
                ),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "responseSchema", RESPONSE_SCHEMA,
                        "temperature", 0.0
                )
        );

        try {
            String rawResponse = restClient.post()
                    .uri(GEMINI_URL + "?key=" + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(rawResponse);
            String jsonText = root.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

            LlmTargetsResponse parsed = objectMapper.readValue(jsonText, LlmTargetsResponse.class);

            if(!parsed.isRelevant() || parsed.threats() == null) {
                return List.of();
            }

            return parsed.threats();

        } catch (org.springframework.web.client.RestClientResponseException e) {
            System.err.println("Gemini Api error (" + e.getStatusCode() + "): " + e.getResponseBodyAsString());
            return List.of();
        } catch (Exception ex) {
            ex.printStackTrace();
            return List.of();
        }
    }

}
