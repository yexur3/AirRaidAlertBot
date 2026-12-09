package com.example.airAlertBot.air_target_processing.chernihiv;

import com.example.airAlertBot.air_target_processing.GeminiTargetExtractor;
import com.example.airAlertBot.air_target_processing.records.TargetInfo;
import com.example.airAlertBot.air_target_processing.TargetsProcessing;
import com.example.airAlertBot.air_target_processing.MessageProcessor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SyspilneChernihivTargetsStrategy implements TargetsProcessing {

    public final GeminiTargetExtractor extractor;
    public final MessageProcessor processor;

    public SyspilneChernihivTargetsStrategy(GeminiTargetExtractor extractor, MessageProcessor processor) {
        this.extractor = extractor;
        this.processor = processor;
    }

    @Override
    public List<TargetInfo> execute(String rawMessageText) {

        if (!processor.shouldProcess(rawMessageText)) {
            return List.of();
        }

        return extractor.extract(
                rawMessageText,
                "Канал Суспільне Чернігів. Якщо область не вказана, локації за замовчуванням стосуються Чернігівської області."
        );
    }

}
