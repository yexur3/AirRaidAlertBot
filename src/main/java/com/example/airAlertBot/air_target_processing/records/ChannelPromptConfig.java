package com.example.airAlertBot.air_target_processing.records;

import com.example.airAlertBot.entities.ChannelPromptEntity;

import java.io.Serializable;
import java.util.List;
import java.util.Locale;

public record ChannelPromptConfig(
        Long telegramChannelId,
        String channelName,
        String contextHint,
        List<String> extraBannedPhrases
) implements Serializable {

    public ChannelPromptConfig {
        extraBannedPhrases = (extraBannedPhrases == null)
                ? List.of()
                : extraBannedPhrases.stream()
                .map(phrase -> phrase.toLowerCase(Locale.ROOT)).toList();
    }

    public static ChannelPromptConfig fromEntity(ChannelPromptEntity entity) {
        return new ChannelPromptConfig(
                entity.getTelegramChannelId(),
                entity.getChannelName(),
                entity.getContextHint(),
                entity.getExtraBannedPhrases()
        );
    }

}
