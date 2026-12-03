package com.example.airAlertBot.air_target_processing;

import java.util.List;

public record LlmTargetsResponse(
    boolean isRelevant,
    List<TargetInfo> threats
) {}