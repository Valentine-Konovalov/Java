package com.example.tiergamer.service;

import com.example.tiergamer.dto.GameDto;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class GameCatalogService {
    private final ObjectMapper objectMapper;
    private final List<GameDto> cachedCatalog = new ArrayList<>();

    public GameCatalogService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        loadCatalog();
    }

    private void loadCatalog() {
        try (InputStream inputStream = new ClassPathResource("data/games.json").getInputStream()) {
            List<GameDto> games = objectMapper.readValue(inputStream, new TypeReference<List<GameDto>>() {});
            cachedCatalog.clear();
            cachedCatalog.addAll(games);
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot load local IGDB-like game catalog", exception);
        }
    }

    public List<GameDto> search(String query) {
        return filtered(query).stream().limit(60).toList();
    }

    public List<GameDto> search(String query, int page, int size) {
        List<GameDto> result = filtered(query);
        int safeSize = Math.max(1, size);
        int safePage = Math.max(0, page);
        int from = safePage * safeSize;
        if (from >= result.size()) {
            return List.of();
        }
        int to = Math.min(from + safeSize, result.size());
        return result.subList(from, to);
    }

    public int totalPages(String query, int size) {
        int safeSize = Math.max(1, size);
        int count = filtered(query).size();
        return Math.max(1, (int) Math.ceil(count / (double) safeSize));
    }

    private List<GameDto> filtered(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        return cachedCatalog.stream()
                .filter(game -> q.isBlank()
                        || game.getTitle().toLowerCase().contains(q)
                        || safe(game.getGenre()).toLowerCase().contains(q)
                        || safe(game.getPlatform()).toLowerCase().contains(q))
                .sorted(Comparator.comparing(GameDto::getTitle))
                .toList();
    }

    public GameDto findByIgdbId(Long igdbId) {
        return cachedCatalog.stream()
                .filter(game -> game.getIgdbId().equals(igdbId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Game not found in catalog: " + igdbId));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
