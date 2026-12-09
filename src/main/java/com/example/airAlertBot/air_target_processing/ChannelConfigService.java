package com.example.airAlertBot.air_target_processing;

import com.example.airAlertBot.entities.ChannelPromptEntity;
import com.example.airAlertBot.repositories.ChannelPromptRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ChannelConfigService {

    private final ChannelPromptRepository channelPromptRepository;

    public ChannelConfigService(ChannelPromptRepository channelPromptRepository) {
        this.channelPromptRepository = channelPromptRepository;
    }

    @Cacheable("")
    public Optional<ChannelPromptEntity> getByTelegramChannelId(Long telegramChannelId) {

    }

}
