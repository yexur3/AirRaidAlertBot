package com.example.airAlertBot.air_target_processing;

import com.example.airAlertBot.air_target_processing.records.TargetInfo;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TargetMessageFormater {

    public String formate(List<TargetInfo> targetInfoList, String channelName) {
        if (targetInfoList == null || targetInfoList.isEmpty()) return "";

        StringBuilder sb = new StringBuilder();

        for(var targetInfo : targetInfoList) {
            appendTargetBlock(targetInfo, sb);
            sb.append("\n\n");
        }

        if (hasText(channelName)) {
            sb.append("\uD83D\uDCE1 <i>").append(escapeHtml(channelName)).append("</i>");
        }

        return sb.toString().trim();
    }

    private void appendTargetBlock(TargetInfo target, StringBuilder sb){
        String typeLabel = String.valueOf(target.objectType());
        String mainTarget = firstNonBlank(target.destination(), target.passingLocation(), target.district(), target.region());

        sb.append("<b>").append(typeLabel);
        if (hasText(target.destination())) {
            sb.append(" → ").append(escapeHtml(target.destination()));
        } else if (hasText(mainTarget)) {
            sb.append(" - ").append(escapeHtml(mainTarget));
        }
        sb.append("<b>");

        List<String> adminParts = new ArrayList<>();
        if (hasText(target.region())) {
            adminParts.add(escapeHtml(shortenAdmin(target.region())));
        }
        if (hasText(target.district())) {
            adminParts.add(escapeHtml(shortenAdmin(target.district())));
        }

        List<String> routeParts = new ArrayList<>();
        if (hasText(target.origin())) {
            routeParts.add("з " + escapeHtml(target.origin()));
        }
        if (hasText(target.passingLocation()) && hasText(target.destination())) {
            routeParts.add("повз " + escapeHtml(target.passingLocation()));
        }
        if (hasText(target.directionDetail())) {
            routeParts.add(escapeHtml(target.directionDetail()));
        }

        String adminLine = String.join(", ", adminParts);
        String routeLine = String.join(" · ", routeParts);

        if (!adminLine.isEmpty() || !routeLine.isEmpty()) {
            sb.append("\\n\uD83D\uDCCD");
            if (!adminLine.isEmpty() && !routeLine.isEmpty()) {
                sb.append(adminLine).append(" · ").append(routeLine);
            } else {
                sb.append(adminLine).append(routeLine);
            }
        }
    }

    private String shortenAdmin(String text) {
        return text.replace("область", "обл.")
                .replace("район", "р-н");
    }

    private String firstNonBlank(String... values) {
        for (String v : values) {
            if (hasText(v)) return v;
        }
        return null;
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
