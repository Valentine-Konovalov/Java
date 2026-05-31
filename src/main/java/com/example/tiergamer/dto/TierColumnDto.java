package com.example.tiergamer.dto;

import java.util.ArrayList;
import java.util.List;

public class TierColumnDto {
    private Long id;
    private String name;
    private int position;
    private List<TierItemDto> items = new ArrayList<>();

    public TierColumnDto() {}
    public TierColumnDto(Long id, String name, int position, List<TierItemDto> items) {
        this.id = id;
        this.name = name;
        this.position = position;
        this.items = items;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    public List<TierItemDto> getItems() { return items; }
    public void setItems(List<TierItemDto> items) { this.items = items; }
}
