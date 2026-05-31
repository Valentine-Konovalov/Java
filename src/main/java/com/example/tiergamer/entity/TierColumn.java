package com.example.tiergamer.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tier_columns")
public class TierColumn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int position;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_list_id", nullable = false)
    private TierList tierList;

    @OneToMany(mappedBy = "tierColumn", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<TierItem> items = new ArrayList<>();

    public TierColumn() {}
    public TierColumn(String name, int position) {
        this.name = name;
        this.position = position;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    public TierList getTierList() { return tierList; }
    public void setTierList(TierList tierList) { this.tierList = tierList; }
    public List<TierItem> getItems() { return items; }
    public void setItems(List<TierItem> items) { this.items = items; }

    public void addItem(TierItem item) {
        item.setTierColumn(this);
        items.add(item);
    }
}
