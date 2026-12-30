package com.example.airAlertBot.air_target_processing.records;

import com.example.airAlertBot.enums.ObjectType;

import java.util.List;

public record TargetInfo(
        ObjectType objectType,
        String region,
        String district,
        List<String> approachingRaions,
        String origin,
        String passingLocation,
        String destination,
        String directionDetail
) {}