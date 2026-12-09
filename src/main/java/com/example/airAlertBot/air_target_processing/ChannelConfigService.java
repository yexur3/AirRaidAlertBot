package com.example.airAlertBot.air_target_processing;

import com.example.airAlertBot.air_target_processing.records.ChannelPromptConfig;
import com.example.airAlertBot.entities.ChannelPromptEntity;
import com.example.airAlertBot.repositories.ChannelPromptRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ChannelConfigService {

    private final ChannelPromptRepository channelPromptRepository;

    public ChannelConfigService(ChannelPromptRepository channelPromptRepository) {
        this.channelPromptRepository = channelPromptRepository;
    }

    @Cacheable(value = "channelConfigs", key = "#telegramChannelId")
    public Optional<ChannelPromptConfig> getByTelegramChannelId(Long telegramChannelId) {
        Optional<ChannelPromptEntity> entity = channelPromptRepository.findByTelegramChannelId(telegramChannelId);

        return entity.map(ChannelPromptConfig::fromEntity);
    }

    @CacheEvict(value = "channelConfigs", allEntries = true)
    public void evictCache() {}

}
