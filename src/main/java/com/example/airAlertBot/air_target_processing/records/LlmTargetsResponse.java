package com.example.airAlertBot.air_target_processing.records;

import java.util.List;

public record LlmTargetsResponse(
    boolean isRelevant,
    List<TargetInfo> threats
) {}