package com.example.airAlertBot.air_target_processing;

import com.example.airAlertBot.repositories.ChannelPromptRepository;
import org.springframework.stereotype.Service;

@Service
public class ChannelConfigService {

    private final ChannelPromptRepository channelPromptRepository;

    public ChannelConfigService(ChannelPromptRepository channelPromptRepository) {
        this.channelPromptRepository = channelPromptRepository;
    }

    

}
