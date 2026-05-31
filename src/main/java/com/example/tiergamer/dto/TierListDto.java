package com.example.tiergamer.dto;

import java.util.ArrayList;
import java.util.List;

public class TierListDto {
    private Long id;
    private String title;
    private List<TierColumnDto> columns = new ArrayList<>();

    public TierListDto() {}
    public TierListDto(Long id, String title, List<TierColumnDto> columns) {
        this.id = id;
        this.title = title;
        this.columns = columns;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public List<TierColumnDto> getColumns() { return columns; }
    public void setColumns(List<TierColumnDto> columns) { this.columns = columns; }
}
