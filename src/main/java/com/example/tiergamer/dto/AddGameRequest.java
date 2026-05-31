package com.example.tiergamer.dto;

public class AddGameRequest {
    private Long igdbId;
    private Long columnId;

    public Long getIgdbId() { return igdbId; }
    public void setIgdbId(Long igdbId) { this.igdbId = igdbId; }
    public Long getColumnId() { return columnId; }
    public void setColumnId(Long columnId) { this.columnId = columnId; }
}
