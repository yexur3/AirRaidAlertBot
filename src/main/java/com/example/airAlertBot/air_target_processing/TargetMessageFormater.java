package com.example.airAlertBot.air_target_processing;

import com.example.airAlertBot.air_target_processing.records.TargetInfo;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TargetMessageFormater {

    public String formate(List<TargetInfo> targetInfoList, String channelName) {
        if (targetInfoList == null || targetInfoList.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder("🚨 <b>Повітряна загроза</b>\n\n");

        for (TargetInfo target : targetInfoList) {
            sb.append("<b>").append(target.objectType()).append("</b>\n");

            if (hasText(target.origin())) {
                sb.append("🛫 <b>Звідки:</b> ").append(escapeHtml(target.origin())).append("\n");
            }
            if (hasText(target.passingLocation())) {
                sb.append("📍 <b>Фіксація:</b> ").append(escapeHtml(target.passingLocation())).append("\n");
            }
            if (hasText(target.destination())) {
                sb.append("🎯 <b>Курс на:</b> ").append(escapeHtml(target.destination())).append("\n");
            }
            if (hasText(target.directionDetail())) {
                sb.append("🧭 <b>Напрямок:</b> ").append(escapeHtml(target.directionDetail())).append("\n");
            }

            sb.append("\n");
        }

        if (hasText(channelName)) {
            sb.append("<i>Джерело: ").append(escapeHtml(channelName)).append("</i>");
        }

        return sb.toString().trim();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

}
