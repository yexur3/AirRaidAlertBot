package com.example.airAlertBot.air_target_processing.shared;

import com.example.airAlertBot.air_target_processing.GeminiTargetExtractor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Pattern;

@Component
public class MessageProcessor {

    private static final Pattern ALLOWED_PATTERN = Pattern.compile(
            "(бпла|шахед|shahed|мопед|ракет|каб|баліст|ціл[ьі]|курс|вектор|лет[иі]т|рух|півн|півд|схід|захід|обл)",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    public static final List<String> HARD_BANNED_PHRASES = List.of(
            "відбій тривоги",
            "відбій загрози",
            "локаційно чисто",
            "дорозвідка",
            "збір на",
            "монобанка",
            "реквізити"
    );

    public final GeminiTargetExtractor extractor;

    public MessageProcessor(GeminiTargetExtractor extractor) {
        this.extractor = extractor;
    }

    public boolean shouldProcess(String rawMessageText) {
        if (rawMessageText == null || rawMessageText.isBlank()) {
            return false;
        }

        if (rawMessageText.length() > 600) {
            return false;
        }

        String normalized = rawMessageText.toLowerCase();

        for (String bannedWord : HARD_BANNED_PHRASES) {
            if (normalized.contains(bannedWord)) {
                return false;
            }
        }

        return ALLOWED_PATTERN.matcher(normalized).find();
    }


}
