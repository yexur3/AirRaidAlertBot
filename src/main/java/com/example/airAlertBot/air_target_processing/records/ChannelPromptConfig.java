package com.example.airAlertBot.air_target_processing.records;

import com.example.airAlertBot.entities.ChannelPromptEntity;

import java.io.Serializable;
import java.util.List;

public record ChannelPromptConfig(
        Long telegramChannelId,
        String channelName,
        String contextHint,
        List<String> extraBannedPhrases
) implements Serializable {

    public ChannelPromptConfig {
        extraBannedPhrases = (extraBannedPhrases == null)
                ? List.of()
                : List.copyOf(extraBannedPhrases);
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
