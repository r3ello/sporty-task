package com.sporty.hometask.repository;

import com.sporty.hometask.domain.Bet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BetRepository extends JpaRepository<Bet, Long> {

    boolean existsByBetId(String betId);

    Optional<Bet> findByBetId(String betId);
}
