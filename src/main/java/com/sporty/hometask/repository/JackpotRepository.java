package com.sporty.hometask.repository;

import com.sporty.hometask.domain.Jackpot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JackpotRepository extends JpaRepository<Jackpot, Long> {

    Optional<Jackpot> findByCode(String code);

    boolean existsByCode(String code);
}
