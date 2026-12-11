package com.example.airAlertBot.air_target_processing.records;

import com.example.airAlertBot.enums.ObjectType;

public record TargetInfo(ObjectType objectType, String region,
                         String district, String origin,
                         String passingLocation, String destination,
                         String directionDetail) {}