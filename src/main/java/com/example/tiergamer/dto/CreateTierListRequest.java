package com.example.tiergamer.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class CreateTierListRequest {
    @NotBlank
    private String title;

    @Min(1)
    @Max(10)
    private int columnCount = 10;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getColumnCount() { return columnCount; }
    public void setColumnCount(int columnCount) { this.columnCount = columnCount; }
}
