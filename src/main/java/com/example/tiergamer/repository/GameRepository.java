package com.example.tiergamer.repository;

import com.example.tiergamer.entity.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GameRepository extends JpaRepository<Game, Long> {
    Optional<Game> findByIgdbId(Long igdbId);
    List<Game> findByTitleContainingIgnoreCase(String title);
}
