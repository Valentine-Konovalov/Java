package com.example.tiergamer.repository;

import com.example.tiergamer.entity.TierColumn;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TierColumnRepository extends JpaRepository<TierColumn, Long> {
    List<TierColumn> findByTierListIdOrderByPositionAsc(Long tierListId);
}
