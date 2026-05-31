package com.example.tiergamer.service;

import com.example.tiergamer.dto.*;
import com.example.tiergamer.entity.*;
import com.example.tiergamer.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class TierListService {
    private final TierListRepository tierListRepository;
    private final TierColumnRepository tierColumnRepository;
    private final TierItemRepository tierItemRepository;
    private final GameRepository gameRepository;
    private final GameCatalogService gameCatalogService;
    private final DtoMapper mapper;

    public TierListService(TierListRepository tierListRepository,
                           TierColumnRepository tierColumnRepository,
                           TierItemRepository tierItemRepository,
                           GameRepository gameRepository,
                           GameCatalogService gameCatalogService,
                           DtoMapper mapper) {
        this.tierListRepository = tierListRepository;
        this.tierColumnRepository = tierColumnRepository;
        this.tierItemRepository = tierItemRepository;
        this.gameRepository = gameRepository;
        this.gameCatalogService = gameCatalogService;
        this.mapper = mapper;
    }

    public List<TierListDto> findAll() {
        return tierListRepository.findAll().stream()
                .sorted(Comparator.comparing(TierList::getCreatedAt).reversed())
                .map(mapper::toTierListDto)
                .toList();
    }

    public TierList findEntity(Long id) {
        return tierListRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tier list not found: " + id));
    }

    public TierListDto findDto(Long id) {
        return mapper.toTierListDto(findEntity(id));
    }

    @Transactional
    public TierListDto create(CreateTierListRequest request) {
        int count = Math.max(1, Math.min(10, request.getColumnCount()));
        TierList tierList = new TierList();
        tierList.setTitle(request.getTitle());

        for (int i = 0; i < count; i++) {
            String name = String.valueOf(10 - i);
            tierList.addColumn(new TierColumn(name, i + 1));
        }
        return mapper.toTierListDto(tierListRepository.save(tierList));
    }

    @Transactional
    public TierListDto updateTitle(Long id, String title) {
        TierList tierList = findEntity(id);
        tierList.setTitle(title);
        return mapper.toTierListDto(tierListRepository.save(tierList));
    }

    @Transactional
    public void delete(Long id) {
        tierListRepository.deleteById(id);
    }

    @Transactional
    public TierListDto updateColumnName(Long columnId, String name) {
        TierColumn column = tierColumnRepository.findById(columnId)
                .orElseThrow(() -> new IllegalArgumentException("Column not found: " + columnId));
        column.setName(name);
        tierColumnRepository.save(column);
        return mapper.toTierListDto(column.getTierList());
    }

    @Transactional
    public TierListDto addGameToColumn(Long tierListId, AddGameRequest request) {
        TierColumn column = tierColumnRepository.findById(request.getColumnId())
                .orElseThrow(() -> new IllegalArgumentException("Column not found: " + request.getColumnId()));

        if (!column.getTierList().getId().equals(tierListId)) {
            throw new IllegalArgumentException("Column does not belong to selected tier list");
        }

        GameDto catalogGame = gameCatalogService.findByIgdbId(request.getIgdbId());
        Game game = gameRepository.findByIgdbId(catalogGame.getIgdbId())
                .orElseGet(() -> gameRepository.save(new Game(
                        catalogGame.getIgdbId(), catalogGame.getTitle(), catalogGame.getGenre(),
                        catalogGame.getPlatform(), catalogGame.getReleaseYear(), catalogGame.getCoverUrl(), catalogGame.getIgdbUrl()
                )));

        int nextPosition = column.getItems().size() + 1;
        TierItem item = new TierItem(game, nextPosition);
        column.addItem(item);
        tierColumnRepository.save(column);
        return mapper.toTierListDto(column.getTierList());
    }

    @Transactional
    public TierListDto removeItem(Long itemId) {
        TierItem item = tierItemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + itemId));
        TierList list = item.getTierColumn().getTierList();
        Long columnId = item.getTierColumn().getId();
        tierItemRepository.delete(item);
        normalizePositions(columnId);
        return mapper.toTierListDto(list);
    }

    @Transactional
    public TierListDto moveItem(Long itemId, String direction) {
        TierItem item = tierItemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + itemId));
        int current = item.getPosition();
        int target = "up".equalsIgnoreCase(direction) ? current - 1 : current + 1;
        return moveItemToColumn(itemId, item.getTierColumn().getId(), target);
    }

    @Transactional
    public TierListDto moveItemToColumn(Long itemId, Long targetColumnId, int targetPosition) {
        TierItem item = tierItemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + itemId));
        TierColumn oldColumn = item.getTierColumn();
        TierColumn targetColumn = tierColumnRepository.findById(targetColumnId)
                .orElseThrow(() -> new IllegalArgumentException("Column not found: " + targetColumnId));

        if (!oldColumn.getTierList().getId().equals(targetColumn.getTierList().getId())) {
            throw new IllegalArgumentException("Cannot move item to another tier list");
        }

        List<TierItem> oldItems = tierItemRepository.findByTierColumnIdOrderByPositionAsc(oldColumn.getId()).stream()
                .filter(existing -> !existing.getId().equals(itemId))
                .toList();

        for (int i = 0; i < oldItems.size(); i++) {
            oldItems.get(i).setPosition(i + 1);
            tierItemRepository.save(oldItems.get(i));
        }

        List<TierItem> targetItems = tierItemRepository.findByTierColumnIdOrderByPositionAsc(targetColumnId).stream()
                .filter(existing -> !existing.getId().equals(itemId))
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));

        int insertIndex = Math.max(0, Math.min(targetPosition - 1, targetItems.size()));
        item.setTierColumn(targetColumn);
        targetItems.add(insertIndex, item);

        for (int i = 0; i < targetItems.size(); i++) {
            TierItem currentItem = targetItems.get(i);
            currentItem.setTierColumn(targetColumn);
            currentItem.setPosition(i + 1);
            tierItemRepository.save(currentItem);
        }

        return mapper.toTierListDto(targetColumn.getTierList());
    }

    @Transactional
    public TierListDto moveColumn(Long tierListId, Long columnId, String direction) {
        TierList tierList = findEntity(tierListId);
        List<TierColumn> columns = tierColumnRepository.findByTierListIdOrderByPositionAsc(tierListId);
        int index = -1;
        for (int i = 0; i < columns.size(); i++) {
            if (columns.get(i).getId().equals(columnId)) {
                index = i;
                break;
            }
        }

        if (index < 0) {
            throw new IllegalArgumentException("Column not found: " + columnId);
        }

        int targetIndex = "up".equalsIgnoreCase(direction) ? index - 1 : index + 1;
        if (targetIndex < 0 || targetIndex >= columns.size()) {
            return mapper.toTierListDto(tierList);
        }

        TierColumn a = columns.get(index);
        TierColumn b = columns.get(targetIndex);
        int temp = a.getPosition();
        a.setPosition(b.getPosition());
        b.setPosition(temp);
        tierColumnRepository.save(a);
        tierColumnRepository.save(b);
        return mapper.toTierListDto(tierList);
    }

    private void normalizePositions(Long columnId) {
        List<TierItem> items = tierItemRepository.findByTierColumnIdOrderByPositionAsc(columnId);
        for (int i = 0; i < items.size(); i++) {
            items.get(i).setPosition(i + 1);
            tierItemRepository.save(items.get(i));
        }
    }
}
