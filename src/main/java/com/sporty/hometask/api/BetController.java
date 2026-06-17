package com.sporty.hometask.api;

import com.sporty.hometask.api.dto.BetAcceptedResponse;
import com.sporty.hometask.api.dto.PlaceBetRequest;
import com.sporty.hometask.api.dto.RewardResponse;
import com.sporty.hometask.service.BetService;
import com.sporty.hometask.service.JackpotOperations;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/bets")
@RequiredArgsConstructor
public class BetController {

    private final BetService betService;
    private final JackpotOperations jackpotOperations;

    /** Use case 1: publish a bet to the {@code jackpot-bets} topic. */
    @PostMapping
    public ResponseEntity<BetAcceptedResponse> placeBet(@Valid @RequestBody PlaceBetRequest request) {
        betService.publish(request.toMessage());
        return ResponseEntity.accepted().body(BetAcceptedResponse.published(request.betId()));
    }

    /** Use case 4: evaluate whether a contributing bet wins the jackpot reward. */
    @PostMapping("/{betId}/reward")
    public ResponseEntity<RewardResponse> evaluateReward(@PathVariable String betId) {
        RewardResponse response = RewardResponse.from(jackpotOperations.evaluateReward(betId));
        return ResponseEntity.ok(response);
    }
}
