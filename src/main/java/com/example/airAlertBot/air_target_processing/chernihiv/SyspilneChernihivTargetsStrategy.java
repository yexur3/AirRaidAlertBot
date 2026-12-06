package com.example.airAlertBot.air_target_processing.chernihiv;

import com.example.airAlertBot.air_target_processing.GeminiTargetExtractor;
import com.example.airAlertBot.air_target_processing.TargetInfo;
import com.example.airAlertBot.air_target_processing.TargetsProcessing;
import com.example.airAlertBot.air_target_processing.shared.MessageProcessor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Pattern;

@Component
public class SyspilneChernihivTargetsStrategy implements TargetsProcessing {

//    private static final Pattern ALLOWED_PATTERN = Pattern.compile(
//            "(бпла|шахед|shahed|мопед|ракет|каб|баліст|ціл[ьі]|курс|вектор|лет[иі]т|рух|півн|півд|схід|захід|обл)",
//            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
//    );
//
//    public static final List<String> HARD_BANNED_PHRASES = List.of(
//            "відбій тривоги",
//            "відбій загрози",
//            "локаційно чисто",
//            "дорозвідка",
//            "збір на",
//            "монобанка",
//            "реквізити"
//    );

    public final GeminiTargetExtractor extractor;
    public final MessageProcessor processor;

    public SyspilneChernihivTargetsStrategy(GeminiTargetExtractor extractor, MessageProcessor processor) {
        this.extractor = extractor;
        this.processor = processor;
    }

    //TODO: make this method be in separate class
//    public boolean shouldProcess(String rawMessageText) {
//        if (rawMessageText == null || rawMessageText.isBlank()) {
//            return false;
//        }
//
//        if (rawMessageText.length() > 600) {
//            return false;
//        }
//
//        String normalized = rawMessageText.toLowerCase();
//
//        for (String bannedWord : HARD_BANNED_PHRASES) {
//            if (normalized.contains(bannedWord)) {
//                return false;
//            }
//        }
//
//        return ALLOWED_PATTERN.matcher(normalized).find();
//    }

    @Override
    public List<TargetInfo> execute(String rawMessageText) {

        if (!processor.shouldProcess(rawMessageText)) {
            return List.of();
        }

        return extractor.extract(
                rawMessageText,
                "Канал Суспільне Чернігів. Якщо область не вказана, локації за замовчуванням стосуються Чернігівської області."
        );
    }

}
