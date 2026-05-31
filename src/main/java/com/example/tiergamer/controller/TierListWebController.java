package com.example.tiergamer.controller;

import com.example.tiergamer.dto.*;
import com.example.tiergamer.service.GameCatalogService;
import com.example.tiergamer.service.TierListJsonService;
import com.example.tiergamer.service.TierListService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Controller
public class TierListWebController {
    private final TierListService tierListService;
    private final GameCatalogService gameCatalogService;
    private final TierListJsonService jsonService;

    public TierListWebController(TierListService tierListService,
                                 GameCatalogService gameCatalogService,
                                 TierListJsonService jsonService) {
        this.tierListService = tierListService;
        this.gameCatalogService = gameCatalogService;
        this.jsonService = jsonService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("tierlists", tierListService.findAll());
        model.addAttribute("request", new CreateTierListRequest());
        return "index";
    }

    @PostMapping("/tierlists")
    public String create(@Valid @ModelAttribute("request") CreateTierListRequest request) {
        TierListDto created = tierListService.create(request);
        return "redirect:/tierlists/" + created.getId();
    }

    @GetMapping("/tierlists/{id}")
    public String details(@PathVariable Long id,
                          @RequestParam(required = false) String query,
                          @RequestParam(defaultValue = "0") int page,
                          Model model) {
        return tierListPage(id, query, page, model);
    }

    @PostMapping("/tierlists/{id}/title")
    public String updateTitle(@PathVariable Long id,
                              @RequestParam String title) {
        tierListService.updateTitle(id, title);
        return "redirect:/tierlists/" + id;
    }

    @PostMapping("/tierlists/{id}/delete")
    public String deleteTierList(@PathVariable Long id) {
        tierListService.delete(id);
        return "redirect:/";
    }

    @PostMapping("/tierlists/{id}/columns/{columnId}")
    public String updateColumn(@PathVariable Long id,
                               @PathVariable Long columnId,
                               @RequestParam String name) {
        tierListService.updateColumnName(columnId, name);
        return "redirect:/tierlists/" + id;
    }

    @PostMapping("/tierlists/{id}/columns/{columnId}/move")
    public String moveColumn(@PathVariable Long id,
                             @PathVariable Long columnId,
                             @RequestParam String direction) {
        tierListService.moveColumn(id, columnId, direction);
        return "redirect:/tierlists/" + id;
    }

    @PostMapping("/tierlists/{id}/games")
    public String addGame(@PathVariable Long id,
                          @RequestParam Long igdbId,
                          @RequestParam Long columnId,
                          @RequestParam(required = false) String query,
                          @RequestParam(defaultValue = "0") int page) {
        AddGameRequest request = new AddGameRequest();
        request.setIgdbId(igdbId);
        request.setColumnId(columnId);
        tierListService.addGameToColumn(id, request);
        String url = "/tierlists/" + id + "?page=" + Math.max(0, page);
        if (query != null && !query.isBlank()) {
            url += "&query=" + java.net.URLEncoder.encode(query, java.nio.charset.StandardCharsets.UTF_8);
        }
        return "redirect:" + url;
    }

    @PostMapping("/tierlists/{id}/items/{itemId}/delete")
    public String removeItem(@PathVariable Long id,
                             @PathVariable Long itemId) {
        tierListService.removeItem(itemId);
        return "redirect:/tierlists/" + id;
    }

    @PostMapping("/tierlists/{id}/items/{itemId}/move")
    public String moveItem(@PathVariable Long id,
                           @PathVariable Long itemId,
                           @RequestParam String direction) {
        tierListService.moveItem(itemId, direction);
        return "redirect:/tierlists/" + id;
    }

    @GetMapping("/tierlists/{id}/export")
    public ResponseEntity<String> export(@PathVariable Long id) throws IOException {
        TierListDto tierList = tierListService.findDto(id);
        String json = jsonService.exportAsJson(tierList);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tiergamer-" + id + ".json")
                .contentType(MediaType.APPLICATION_JSON)
                .body(json);
    }

    @PostMapping("/tierlists/import")
    public String importTierList(@RequestParam("file") MultipartFile file) throws IOException {
        TierListDto imported = jsonService.importFromFile(file);
        return "redirect:/tierlists/" + imported.getId();
    }

    private String tierListPage(Long id, String query, int page, Model model) {
        int safePage = Math.max(0, page);
        model.addAttribute("tierlist", tierListService.findDto(id));
        model.addAttribute("searchResults", gameCatalogService.search(query, safePage, 10));
        model.addAttribute("query", query == null ? "" : query);
        model.addAttribute("page", safePage);
        model.addAttribute("totalPages", gameCatalogService.totalPages(query, 10));
        return "tierlist";
    }
}
