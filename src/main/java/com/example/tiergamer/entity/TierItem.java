package com.example.tiergamer.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tier_items")
public class TierItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_column_id", nullable = false)
    private TierColumn tierColumn;

    @Column(nullable = false)
    private int position;

    public TierItem() {}
    public TierItem(Game game, int position) {
        this.game = game;
        this.position = position;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Game getGame() { return game; }
    public void setGame(Game game) { this.game = game; }
    public TierColumn getTierColumn() { return tierColumn; }
    public void setTierColumn(TierColumn tierColumn) { this.tierColumn = tierColumn; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
}
