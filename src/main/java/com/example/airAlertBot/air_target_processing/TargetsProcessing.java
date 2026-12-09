package com.example.airAlertBot.air_target_processing;

import com.example.airAlertBot.air_target_processing.records.TargetInfo;

import java.util.List;

public interface TargetsProcessing {
    List<TargetInfo> execute(String rawMessageText);
}
