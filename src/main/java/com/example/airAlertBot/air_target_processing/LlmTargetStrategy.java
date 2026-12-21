package com.example.airAlertBot.air_target_processing;

import com.example.airAlertBot.air_target_processing.records.ChannelPromptConfig;
import com.example.airAlertBot.air_target_processing.records.TargetInfo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class LlmTargetStrategy {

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

    private final ChannelConfigService channelConfigService;
    private final GeminiTargetExtractor extractor;
    private final TargetMessageFormater targetMessageFormater;

    public LlmTargetStrategy(ChannelConfigService channelConfigService, GeminiTargetExtractor extractor,
                             TargetMessageFormater targetMessageFormater) {
        this.channelConfigService = channelConfigService;
        this.extractor = extractor;
        this.targetMessageFormater = targetMessageFormater;
    }

    public boolean shouldProcess(String rawMessageText, List<String> extraBannedWords) {
        if (rawMessageText == null || rawMessageText.isBlank() || rawMessageText.length() > 600) {
            return false;
        }

        String normalized = rawMessageText.toLowerCase();

        for (String bannedWord : HARD_BANNED_PHRASES) {
            if (normalized.contains(bannedWord)) {
                return false;
            }
        }

        for (String extraBannedWord : extraBannedWords) {
            if (normalized.contains(extraBannedWord)) {
                return false;
            }
        }

        return ALLOWED_PATTERN.matcher(normalized).find();
    }

    //TODO: 1. розсилання повідомлень про тривогу в сусідніх областях
    // 2. заборона надсилання повідомлень із неофіційних каналів якщо стоїть така заборона
    // 3. додавання більше областей і міст

    public List<TargetInfo> execute(Long chatId, String rawMessageText) {
        Optional<ChannelPromptConfig> config = channelConfigService.getByTelegramChannelId(chatId);

        if (config.isEmpty()) {
            return null;
        }

        if (!shouldProcess(rawMessageText, config.get().extraBannedPhrases())){
            return null;
        }

        return extractor.extract(rawMessageText, config.get().contextHint());
    }

    public String makeText(List<TargetInfo> targetInfos, String channelName) {
        return targetMessageFormater.formate(targetInfos, channelName);
    }

}
