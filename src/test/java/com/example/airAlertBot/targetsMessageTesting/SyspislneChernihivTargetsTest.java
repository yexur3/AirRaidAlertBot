package com.example.airAlertBot.targetsMessageTesting;

import com.example.airAlertBot.air_target_processing.GeminiTargetExtractor;
import com.example.airAlertBot.air_target_processing.records.TargetInfo;
import com.example.airAlertBot.air_target_processing.chernihiv.SyspilneChernihivTargetsStrategy;
import com.example.airAlertBot.air_target_processing.MessageProcessor;
import com.example.airAlertBot.enums.ObjectType;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {
        GeminiTargetExtractor.class,
        SyspilneChernihivTargetsStrategy.class,
        MessageProcessor.class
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
        targets.forEach(System.out::println);

        assertEquals(2, targets.size());

        TargetInfo firstTarget = targets.get(0);
        assertEquals(ObjectType.MISSILES, firstTarget.objectType());
        assertEquals(null, firstTarget.origin());
        assertEquals("Чернігівська область", firstTarget.passingLocation());
        assertEquals("Славутич", firstTarget.destination());
        assertEquals(null, firstTarget.directionDetail());

        TargetInfo secondTarget = targets.get(1);
        assertEquals("Гончарівське", secondTarget.destination());
    }

    @Test
    @Disabled
    void parseDrones() {
        String message = "\uD83D\uDD3A Чернігівщина: реактивний БпЛА курсом на Ніжин з півночі.\n" +
                "\n" +
                "За інформацією Повітряних сил ЗСУ";

        List<TargetInfo> targetInfos = strategy.execute(message);
        targetInfos.forEach(System.out::println);

        assertEquals(1, targetInfos.size());

        TargetInfo targetInfo = targetInfos.get(0);
        assertEquals(ObjectType.JET_DRONES, targetInfo.objectType());
        assertNull(targetInfo.origin());
        assertEquals("Чернігівська область", targetInfo.passingLocation());
        assertEquals("Ніжин", targetInfo.destination());
        assertEquals("з півночі", targetInfo.directionDetail());
    }

    @Test
    @Disabled
    void parseDrones2() {
        String message = "\uD83D\uDD3BЧернігівщина: реактивний БпЛА повз Гончарівське курсом на Остер.\n" +
                "\n" +
                "За інформацією Повітряних сил ЗСУ.";

        List<TargetInfo> targetInfos = strategy.execute(message);
        targetInfos.forEach(System.out::println);

        assertEquals(1, targetInfos.size());

        TargetInfo targetInfo = targetInfos.get(0);
        assertEquals(ObjectType.JET_DRONES, targetInfo.objectType());
        assertNull(targetInfo.origin());
        assertEquals("Гончарівське", targetInfo.passingLocation());
        assertEquals("Остер", targetInfo.destination());
        assertNull(targetInfo.directionDetail());
    }

    @Test
    void parseDrones3() {
        String message = "\uD83D\uDD3BЧернігівщина: реактивні БпЛА вздовж кордону з Білоруссю у західному напрямку.\n" +
                "\n" +
                "За інформацією Повітряних сил ЗСУ.";

        List<TargetInfo> targetInfos = strategy.execute(message);
        targetInfos.forEach(System.out::println);

        assertEquals(1, targetInfos.size());

        TargetInfo targetInfo = targetInfos.get(0);
        assertEquals(ObjectType.JET_DRONES, targetInfo.objectType());
        assertNull(targetInfo.origin());
        assertEquals("кордон Білорусі", targetInfo.passingLocation());
        assertNull(targetInfo.destination());
        assertEquals("західний напрямок", targetInfo.directionDetail());
    }

    @Test
    void badTest() {
        String message = "⚡\uFE0F Унаслідок аварії на об'єкті електропостачання знеструмлено близько 285 тисяч абонентів у Корюківському, Новгород-Сіверському і Чернігівському районах.\n" +
                "\n" +
                " За інформацією АТ \"Чернігівобленерго\".";

        List<TargetInfo> targetInfos = strategy.execute(message);

        assertEquals(List.of(), targetInfos);
    }
}
