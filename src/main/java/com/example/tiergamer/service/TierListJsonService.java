package com.example.tiergamer.service;

import com.example.tiergamer.dto.*;
import com.example.tiergamer.entity.*;
import com.example.tiergamer.repository.GameRepository;
import com.example.tiergamer.repository.TierListRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class TierListJsonService {
    private final ObjectMapper objectMapper;
    private final TierListRepository tierListRepository;
    private final GameRepository gameRepository;
    private final DtoMapper mapper;

    public TierListJsonService(ObjectMapper objectMapper, TierListRepository tierListRepository,
                               GameRepository gameRepository, DtoMapper mapper) {
        this.objectMapper = objectMapper;
        this.tierListRepository = tierListRepository;
        this.gameRepository = gameRepository;
        this.mapper = mapper;
    }

    public String exportAsJson(TierListDto tierListDto) throws IOException {
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(tierListDto);
    }

    @Transactional
    public TierListDto importFromFile(MultipartFile file) throws IOException {
        TierListDto dto = objectMapper.readValue(file.getInputStream(), TierListDto.class);
        return importDto(dto);
    }

    @Transactional
    public TierListDto importDto(TierListDto dto) {
        TierList tierList = new TierList();
        tierList.setTitle(dto.getTitle() == null || dto.getTitle().isBlank() ? "Imported tier list" : dto.getTitle());

        List<TierColumnDto> columns = dto.getColumns();
        for (int i = 0; i < columns.size() && i < 10; i++) {
            TierColumnDto columnDto = columns.get(i);
            TierColumn column = new TierColumn(columnDto.getName(), i + 1);
            tierList.addColumn(column);

            List<TierItemDto> items = columnDto.getItems();
            for (int j = 0; j < items.size(); j++) {
                GameDto gameDto = items.get(j).getGame();
                Game game = gameRepository.findByIgdbId(gameDto.getIgdbId())
                        .orElseGet(() -> gameRepository.save(new Game(
                                gameDto.getIgdbId(), gameDto.getTitle(), gameDto.getGenre(),
                                gameDto.getPlatform(), gameDto.getReleaseYear(), gameDto.getCoverUrl(), gameDto.getIgdbUrl()
                        )));
                column.addItem(new TierItem(game, j + 1));
            }
        }
        TierList saved = tierListRepository.save(tierList);
        return mapper.toTierListDto(saved);
    }
}
