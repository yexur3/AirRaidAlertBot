package com.example.airAlertBot.air_target_processing;

import com.example.airAlertBot.air_target_processing.records.LlmTargetsResponse;
import com.example.airAlertBot.air_target_processing.records.TargetInfo;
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
                                            "region", Map.of("type", "STRING", "nullable", true),
                                            "district", Map.of("type", "STRING", "nullable", true),
                                            "approachingDistricts", Map.of(
                                                    "type", "ARRAY",
                                                    "items", Map.of("type", "STRING")
                                            ),
                                            "origin", Map.of("type", "STRING", "nullable", true),
                                            "passingLocation", Map.of("type", "STRING", "nullable", true),
                                            "destination", Map.of("type", "STRING", "nullable", true),
                                            "directionDetail", Map.of("type", "STRING", "nullable", true)
                                    ),
                                    "required", List.of("objectType", "approachingDistricts")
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
        - objectType: тип цілі (шахед/мопед/БПЛА -> DRONES, реактивний БПЛА -> JET_DRONES, крилата ракета -> MISSILES, балістика -> BALLISTICS_MISSILES, КАБ -> KAB, бандероль -> BANDEROL).
        - region: область України у називному відмінку (наприклад: "Чернігівська область", "Сумська область", або "м. Київ"). Визначай із тексту посту або контексту каналу.
        - district: обласний район України у називному відмінку згідно з актуальним адміністративно-територіальним устроєм (наприклад: "Ніжинський район", "Броварський район", "Сумський район").
          * Якщо район вказано прямо ("у Броварському районі") — нормалізуй до називного відмінка ("Броварський район").
          * Якщо вказано лише населений пункт ("курсом на Остер") — самостійно визнач, до якого району області він належить ("Чернігівський район").
          * Якщо ціль летить з одного місця в інше — визначай район передусім за destination (куди летить), а якщо destination відсутній — за passingLocation.
          * Якщо в тексті вказана лише область загалом ("БпЛА на Сумщині") і конкретний район визначити неможливо, або це м. Київ — став null.
        - approachingDistricts: масив рядків із 1–2 сусідніх районів України у називному відмінку (наприклад: ["Броварський район", "Вишгородський район"]), у бік яких рухається ціль.
          * Визначай за вказаним курсом, стороною світу або траєкторією руху (включно з районами сусідніх областей, якщо ціль летить у бік межі області).
          * Не включай сюди поточний район, уже вказаний у полі district.
          * Якщо курс чи напрямок руху невідомий, загроза локальна або district дорівнює null — повертай порожній масив [].
        - origin: ТІЛЬКИ якщо явно вказано, звідки запущено або з якого боку зайшла ціль (прийменники "з", "із", "зі", "з боку"). Якщо ціль летить "вздовж" кордону, річки чи траси — це НЕ origin, залишай null.
        - passingLocation: конкретне місце фіксації, населений пункт або орієнтир, повз/вздовж якого летить ціль (наприклад: "вздовж кордону з Білоруссю" -> "кордон Білорусі"). Якщо в тексті немає конкретного місця прольоту, але повідомлення починається з назви області перед двокрапкою ("Чернігівщина:") — записуй цю область ("Чернігівська область").
        - destination: конкретний населений пункт або область, куди летить ціль (у називному відмінку).
        - directionDetail: заповнюй ТІЛЬКИ якщо в тексті буквально присутні слова про сторону світу чи характер руху (наприклад: "у західному напрямку" -> "західний напрямок", "з півночі", "маневрує"). КАТЕГОРИЧНО ЗАБОРОНЕНО самостійно вираховувати напрямок за сторонами світу між містами. Якщо вказано лише місто призначення ("курсом на Остер") і в тексті немає слів про сторону світу — обов'язково став null.
        Загальні вимоги:
        1. Усі назви приводь до НАЗИВНОГО відмінку та виправляй друкарські помилки.
        2. Якщо значення для поля відсутнє в тексті — став null (для approachingDistricts — порожній масив []). Не вигадуй дані.
        3. Якщо повідомлення про відбій, локаційно втрачену ціль, роботу ППО без активних цілей або новини — став isRelevant = false і повертай порожній масив threats.
        4. Контекст джерела: %s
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
