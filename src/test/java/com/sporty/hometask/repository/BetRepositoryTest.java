package com.sporty.hometask.repository;

import com.sporty.hometask.domain.Bet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


@DataJpaTest
class BetRepositoryTest {

    @Autowired
    private BetRepository betRepository;

    @Test
    void assignsSurrogateKeyAndFindsByBusinessId() {
        Bet saved = betRepository.saveAndFlush(bet("bet-1"));

        assertThat(saved.getId()).isNotNull(); // generated surrogate PK
        assertThat(betRepository.findByBetId("bet-1")).isPresent();
        assertThat(betRepository.existsByBetId("bet-1")).isTrue();
    }

    @Test
    void rejectsDuplicateBetId() {
        betRepository.saveAndFlush(bet("bet-1"));

        assertThatThrownBy(() -> betRepository.saveAndFlush(bet("bet-1")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Bet bet(String betId) {
        return Bet.builder()
                .betId(betId)
                .userId("user-1")
                .jackpotId("jackpot-fixed")
                .amount(new BigDecimal("100"))
                .build();
    }
}
