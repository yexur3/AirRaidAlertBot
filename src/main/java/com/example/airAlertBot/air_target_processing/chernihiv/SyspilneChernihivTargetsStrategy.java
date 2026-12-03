package com.example.airAlertBot.air_target_processing.chernihiv;

import com.example.airAlertBot.air_target_processing.GeminiTargetExtractor;
import com.example.airAlertBot.air_target_processing.TargetInfo;
import com.example.airAlertBot.air_target_processing.TargetsProcessing;
import com.example.airAlertBot.enums.ObjectType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class SyspilneChernihivTargetsStrategy implements TargetsProcessing {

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

    public SyspilneChernihivTargetsStrategy(GeminiTargetExtractor extractor) {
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

    @Override
    public List<TargetInfo> execute(String rawMessageText) {

        if (!shouldProcess(rawMessageText)) {
            return List.of();
        }

        return extractor.extract(
                rawMessageText,
                "Канал Суспільне Чернігів. Якщо область не вказана, локації за замовчуванням стосуються Чернігівської області."
        );
    }

//    @Override
//    public List<TargetInfo> execute(String rawMessageText) {
//        List<TargetInfo> result = new ArrayList<>();
//
//        ObjectType objectType = null;
//        if(rawMessageText.startsWith("\uD83D\uDD3A")){
//            if (rawMessageText.contains("Ударні БпЛА")) {
//                objectType = ObjectType.DRONES;
//            } else if (rawMessageText.contains("Реактивні БпЛА") || rawMessageText.toLowerCase().contains("реактивн")) {
//                objectType = ObjectType.JET_DRONES;
//            } else if (rawMessageText.contains("БпЛА")) {
//                objectType = ObjectType.DRONES;
//            } else if (rawMessageText.contains("«Бандероль»")) {
//                objectType = ObjectType.BANDEROL;
//            } else if (rawMessageText.contains("Балістична")) {
//                objectType = ObjectType.BALLISTICS_MISSILES;
//            } else {
//                return result;
//            }
//        }
//
//        String origin = null;
//        if(rawMessageText.contains("з Брянської області") || rawMessageText.contains("з Брянської обл.") || rawMessageText.contains("з Брянщини")) {
//            origin = "з Брянської області";
//        } else if (rawMessageText.contains("з Чернгівщини")) {
//            origin = "з Чернігівщини";
//        } else if (rawMessageText.contains("з півночі")) {
//            origin = "з півночі Чернігівщини";
//        }
//
//        // TODO: Доробити нормально розподілення по локації де летить
//        Pattern pattern = Pattern.compile(
//                "(?iu)\\bз\\s+(?=\\p{L}{11,12}\\b)Ч?е?р?н?і?г?і?в?щ?и?н?и?\\b"
//        );
//        String passingLocation = null;
//        if (rawMessageText.contains("Чернігівщина:") || rawMessageText.contains("на Чернігівщині") || pattern.matcher(rawMessageText).find()) {
//            passingLocation = "Чернігівська область";
//        } else if (rawMessageText.contains("повз Сновськ")) {
//            passingLocation = "Корюківський район";
//        }
//
//        String directionDetail = null;
//
//        String destination = null;
//        if(rawMessageText.contains("на північ Чернігівщини")) {
//            result.add(new TargetInfo(objectType, origin, passingLocation, "Корюківський", directionDetail));
//            result.add(new TargetInfo(objectType, origin, passingLocation, "Чернігівський", directionDetail));
//            result.add(new TargetInfo(objectType, origin, passingLocation, "Новгород-Сіверський", directionDetail));
//        } else if (rawMessageText.contains("на Київщину") || rawMessageText.contains("на північ Київщини")) {
//            result.add(new TargetInfo(objectType, origin, passingLocation, "Вишгородський", directionDetail));
//            result.add(new TargetInfo(objectType, origin, passingLocation, "Броварський", directionDetail));
//        }
//
//        return result;
//    }
}
