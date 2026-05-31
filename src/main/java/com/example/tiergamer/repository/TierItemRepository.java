package com.example.tiergamer.repository;

import com.example.tiergamer.entity.TierItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TierItemRepository extends JpaRepository<TierItem, Long> {
    List<TierItem> findByTierColumnIdOrderByPositionAsc(Long tierColumnId);
}
