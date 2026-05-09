package com.bapting.domain.matching.repository;

import com.bapting.domain.matching.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchRepository extends JpaRepository<Match, Long> {
}
