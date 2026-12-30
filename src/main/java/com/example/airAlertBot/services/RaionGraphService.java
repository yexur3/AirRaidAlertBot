package com.example.airAlertBot.services;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Service
public class RaionGraphService {

    private final Map<String, Set<String>> neighborsMap = new HashMap<>();

    public RaionGraphService(ObjectMapper mapper) throws IOException {
        var resource = new ClassPathResource("districts-neighbors.json");
        try (InputStream is = resource.getInputStream()) {
            Map<String, List<String>> raw = mapper.readValue(is, new TypeReference<>() {});
            raw.forEach((raion, neighbors) ->
                    neighborsMap.put(normalize(raion), Set.copyOf(neighbors)));
        }
    }

    public Set<String> getNeighbors(String raion) {
        if (raion == null || raion.isBlank()) return Set.of();

        return neighborsMap.getOrDefault(normalize(raion), Set.of());
    }

    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

}
