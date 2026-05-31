package com.example.tiergamer.dto;

public class TierItemDto {
    private Long id;
    private int position;
    private GameDto game;

    public TierItemDto() {}
    public TierItemDto(Long id, int position, GameDto game) {
        this.id = id;
        this.position = position;
        this.game = game;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    public GameDto getGame() { return game; }
    public void setGame(GameDto game) { this.game = game; }
}
