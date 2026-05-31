package com.example.tiergamer.controller;

import com.example.tiergamer.dto.*;
import com.example.tiergamer.service.GameCatalogService;
import com.example.tiergamer.service.TierListJsonService;
import com.example.tiergamer.service.TierListService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api")
public class TierListRestController {
    private final TierListService tierListService;
    private final GameCatalogService gameCatalogService;
    private final TierListJsonService jsonService;

    public TierListRestController(TierListService tierListService, GameCatalogService gameCatalogService,
                                  TierListJsonService jsonService) {
        this.tierListService = tierListService;
        this.gameCatalogService = gameCatalogService;
        this.jsonService = jsonService;
    }

    @GetMapping("/tierlists")
    public List<TierListDto> allTierLists() {
        return tierListService.findAll();
    }

    @GetMapping("/tierlists/{id}")
    public TierListDto oneTierList(@PathVariable Long id) {
        return tierListService.findDto(id);
    }

    @PostMapping("/tierlists")
    public TierListDto createTierList(@Valid @RequestBody CreateTierListRequest request) {
        return tierListService.create(request);
    }

    @PutMapping("/tierlists/{id}")
    public TierListDto updateTierList(@PathVariable Long id, @RequestBody CreateTierListRequest request) {
        return tierListService.updateTitle(id, request.getTitle());
    }

    @DeleteMapping("/tierlists/{id}")
    public void deleteTierList(@PathVariable Long id) {
        tierListService.delete(id);
    }

    @PutMapping("/columns/{columnId}")
    public TierListDto updateColumnName(@PathVariable Long columnId, @RequestParam String name) {
        return tierListService.updateColumnName(columnId, name);
    }

    @GetMapping("/games/search")
    public List<GameDto> searchGames(@RequestParam(defaultValue = "") String query) {
        return gameCatalogService.search(query);
    }

    @GetMapping(value = "/games/{igdbId}/cover", produces = "image/svg+xml")
    public ResponseEntity<byte[]> gameCover(@PathVariable Long igdbId) {
        GameDto game = gameCatalogService.findByIgdbId(igdbId);
        String title = escapeXml(game.getTitle());
        String genre = escapeXml(game.getGenre());
        int hue = Math.abs(game.getTitle().hashCode()) % 360;
        String svg = """
                <svg xmlns='http://www.w3.org/2000/svg' width='180' height='240' viewBox='0 0 180 240'>
                  <defs>
                    <linearGradient id='g' x1='0' x2='1' y1='0' y2='1'>
                      <stop offset='0%%' stop-color='hsl(%d, 85%%, 45%%)'/>
                      <stop offset='100%%' stop-color='hsl(%d, 85%%, 18%%)'/>
                    </linearGradient>
                  </defs>
                  <rect width='180' height='240' fill='url(#g)'/>
                  <rect x='10' y='10' width='160' height='220' rx='16' fill='rgba(0,0,0,0.22)' stroke='rgba(255,255,255,0.35)'/>
                  <text x='90' y='92' text-anchor='middle' font-family='Arial, sans-serif' font-size='20' font-weight='800' fill='white'>%s</text>
                  <text x='90' y='130' text-anchor='middle' font-family='Arial, sans-serif' font-size='13' fill='rgba(255,255,255,0.86)'>%s</text>
                  <text x='90' y='210' text-anchor='middle' font-family='Arial, sans-serif' font-size='12' fill='rgba(255,255,255,0.7)'>TierGamer</text>
                </svg>
                """.formatted(hue, (hue + 80) % 360, title, genre);
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("image/svg+xml"))
                .body(svg.getBytes(StandardCharsets.UTF_8));
    }

    @PostMapping("/tierlists/{id}/games")
    public TierListDto addGame(@PathVariable Long id, @RequestBody AddGameRequest request) {
        return tierListService.addGameToColumn(id, request);
    }

    @DeleteMapping("/items/{itemId}")
    public TierListDto removeItem(@PathVariable Long itemId) {
        return tierListService.removeItem(itemId);
    }

    @PostMapping("/items/{itemId}/move")
    public TierListDto moveItem(@PathVariable Long itemId, @RequestParam String direction) {
        return tierListService.moveItem(itemId, direction);
    }

    @PatchMapping("/items/{itemId}/position")
    public TierListDto moveItemToPosition(@PathVariable Long itemId, @RequestBody MoveItemRequest request) {
        return tierListService.moveItemToColumn(itemId, request.getTargetColumnId(), request.getTargetPosition());
    }

    @PostMapping("/tierlists/{id}/columns/{columnId}/move")
    public TierListDto moveColumn(@PathVariable Long id, @PathVariable Long columnId, @RequestParam String direction) {
        return tierListService.moveColumn(id, columnId, direction);
    }

    @GetMapping("/tierlists/{id}/export")
    public ResponseEntity<String> exportTierList(@PathVariable Long id) throws IOException {
        TierListDto tierList = tierListService.findDto(id);
        String json = jsonService.exportAsJson(tierList);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tiergamer-" + id + ".json")
                .contentType(MediaType.APPLICATION_JSON)
                .body(json);
    }

    @PostMapping(value = "/tierlists/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public TierListDto importTierList(@RequestParam("file") MultipartFile file) throws IOException {
        return jsonService.importFromFile(file);
    }

    private String escapeXml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}

