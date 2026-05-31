package com.example.tiergamer.service;

import com.example.tiergamer.dto.*;
import com.example.tiergamer.entity.*;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class DtoMapper {
    public GameDto toGameDto(Game game) {
        return new GameDto(game.getId(), game.getIgdbId(), game.getTitle(), game.getGenre(),
                game.getPlatform(), game.getReleaseYear(), game.getCoverUrl(), game.getIgdbUrl());
    }

    public TierItemDto toTierItemDto(TierItem item) {
        return new TierItemDto(item.getId(), item.getPosition(), toGameDto(item.getGame()));
    }

    public TierColumnDto toTierColumnDto(TierColumn column) {
        List<TierItemDto> items = column.getItems().stream()
                .sorted(Comparator.comparingInt(TierItem::getPosition))
                .map(this::toTierItemDto)
                .toList();
        return new TierColumnDto(column.getId(), column.getName(), column.getPosition(), items);
    }

    public TierListDto toTierListDto(TierList tierList) {
        List<TierColumnDto> columns = tierList.getColumns().stream()
                .sorted(Comparator.comparingInt(TierColumn::getPosition))
                .map(this::toTierColumnDto)
                .toList();
        return new TierListDto(tierList.getId(), tierList.getTitle(), columns);
    }
}
