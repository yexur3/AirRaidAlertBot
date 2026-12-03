package com.example.airAlertBot.air_target_processing;

import com.example.airAlertBot.air_target_processing.chernihiv.SyspilneChernihivTargetsStrategy;
import com.example.airAlertBot.air_target_processing.shared.NotImplementedTagretProcessing;
import com.example.airAlertBot.enums.ChannelsId;
import org.springframework.stereotype.Component;

@Component
public class TargetStrategyFactory {

    private final SyspilneChernihivTargetsStrategy syspilneChernihivTargetsStrategy;

    public TargetStrategyFactory(SyspilneChernihivTargetsStrategy syspilneChernihivTargetsStrategy) {
        this.syspilneChernihivTargetsStrategy = syspilneChernihivTargetsStrategy;
    }

    public TargetsProcessing getChannelFromSends(ChannelsId channelsId){
        return switch (channelsId) {
            case SYSPILNE_CHERNIHIV -> syspilneChernihivTargetsStrategy;
            case LOVE_CHERNIHIV, TRYVOHA_CHERNIHIV, REAL_KYIV, POVITRYANI_SYLY_ZS_UKRAINE ->
                new NotImplementedTagretProcessing();
            default -> throw new IllegalStateException("Invalid channel id! " + channelsId);
        };
    }
}
