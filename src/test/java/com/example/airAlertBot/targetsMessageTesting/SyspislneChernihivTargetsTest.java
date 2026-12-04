package com.example.airAlertBot.targetsMessageTesting;

import com.example.airAlertBot.air_target_processing.GeminiTargetExtractor;
import com.example.airAlertBot.air_target_processing.TargetInfo;
import com.example.airAlertBot.air_target_processing.chernihiv.SyspilneChernihivTargetsStrategy;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {
        GeminiTargetExtractor.class,
        SyspilneChernihivTargetsStrategy.class
})
public class SyspislneChernihivTargetsTest {

    @Autowired
    private SyspilneChernihivTargetsStrategy strategy;

    @Test
    @Disabled
    void shouldParseComplexRealMessage() {
        String message = "\uD83D\uDD3AЧернігівщина: крилаті ракети в напрямку Славутича, Гончарівського.\n" +
                "\n" +
                "За інформацією Повітряних сил ЗСУ.";

        List<TargetInfo> targets = strategy.execute(message);

        assertFalse(targets.isEmpty());

        
    }

}
