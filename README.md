# Jackpot Contribution & Reward Service

A Spring Boot backend that receives bets, contributes each bet to a matching
jackpot pool, and evaluates bets for a jackpot reward.

It implements the five required use cases:

1. An API endpoint to publish a bet to the `jackpot-bets` topic.
2. A consumer that listens to `jackpot-bets`.
3. Each consumed bet contributes to its matching jackpot pool.
4. An API endpoint to evaluate whether a bet wins the jackpot reward.
5. On a win, the reward is recorded and the pool is reset to its initial value.

## Tech stack

- Java 21, Spring Boot 3.5
- Spring Web (REST), Spring Data JPA, H2 (in-memory), Bean Validation, Lombok
- JUnit 5 + Mockito + AssertJ

## How to run

From the project root:

```bash
./mvnw spring-boot:run        # macOS/Linux
mvnw.cmd spring-boot:run      # Windows
```

The app starts on **http://localhost:8080**. On startup it seeds two demo
jackpots (see below). No external infrastructure is required.

Run the tests:

```bash
./mvnw test
```

> **Note for restricted networks:** if your machine sits behind a TLS-intercepting
> proxy and dependency downloads fail with `PKIX path building failed`, add
> `-Daether.connector.https.securityMode=insecure` to the Maven command. This is
> only needed the first time, to populate the local `~/.m2` cache.

## Seeded jackpots

| Jackpot ID         | Initial pool | Contribution                                   | Reward chance                                         |
|--------------------|--------------|------------------------------------------------|-------------------------------------------------------|
| `jackpot-fixed`    | 1000.00      | FIXED – 5% of stake                            | FIXED – 10%                                           |
| `jackpot-variable` | 5000.00      | VARIABLE – starts 10%, −0.0001%/pool unit, floor 1% | VARIABLE – starts 1%, +0.001%/pool unit, 100% at pool 20000 |

## API

### 1. Publish a bet — `POST /api/v1/bets`

```bash
curl -X POST http://localhost:8080/api/v1/bets \
  -H "Content-Type: application/json" \
  -d '{"betId":"bet-001","userId":"user-7","jackpotId":"jackpot-fixed","amount":200.00}'
```

`202 Accepted`

```json
{ "betId": "bet-001", "status": "PUBLISHED" }
```

The bet is published to `jackpot-bets`; the consumer then persists the bet,
applies the contribution strategy, updates the pool, and records a
`JackpotContribution`. Invalid bodies return `400` with a problem-detail message.

### 2. Evaluate reward — `POST /api/v1/bets/{betId}/reward`

```bash
curl -X POST http://localhost:8080/api/v1/bets/bet-001/reward
```

`200 OK`

```json
{
  "betId": "bet-001",
  "jackpotId": "jackpot-fixed",
  "won": true,
  "rewardAmount": 1010.00,
  "message": "Congratulations! The bet won the jackpot."
}
```

A win pays out the whole current pool, records a `JackpotReward`, and resets the
pool to its initial value. Evaluating an unknown/unprocessed bet returns `404`.

## How it works

```
POST /bets ──▶ BetService ──▶ BetEventPublisher ──▶ (topic: jackpot-bets)
                                                          │
                                                          ▼
                                          BetEventConsumer ──▶ JackpotService.contribute()
                                                                   (match jackpot, apply
                                                                    ContributionStrategy,
                                                                    update pool, save record)

POST /bets/{id}/reward ──▶ JackpotService.evaluateReward()
                              (apply RewardStrategy → win draw →
                               on win: save reward + reset pool)
```

### Design highlights

- **Layered structure:** `api` (controllers + DTOs) → `service` → `domain`
  (entities + strategies) → `repository`. Money is `BigDecimal` throughout.

- **Strategy pattern for the two configurable behaviours** — the part the spec
  explicitly asks to keep extensible. Each jackpot stores a `type` plus its
  parameters; a resolver maps the type to a Spring bean:
  - `ContributionStrategy` → `FixedContributionStrategy`, `VariableContributionStrategy`
  - `RewardStrategy` → `FixedRewardStrategy`, `VariableRewardStrategy`

  Adding a third configuration is purely additive: add an enum value and a new
  bean — no existing code changes (Open/Closed).

- **Kafka seam (mocked by default).** The assignment allows mocking Kafka. The
  default `MockBetEventPublisher` logs the payload and re-emits it as an
  in-process event that `BetEventConsumer` handles, preserving
  producer → topic → consumer decoupling with zero infrastructure. Swapping in a
  real Kafka `KafkaTemplate` publisher + `@KafkaListener` means implementing the
  `BetEventPublisher` interface and delegating the listener to the same
  `JackpotService.contribute(...)` — no caller changes.

- **Concurrency:** the `Jackpot` pool has two competing writers — contributions
  (consumer) and reward resets (API). It's guarded with optimistic locking
  (`@Version`); `JackpotOperations` wraps the transactional `JackpotService` with
  `@Retryable(OptimisticLockingFailureException)`, so a losing update is re-run on a
  fresh read (which also recomputes the VARIABLE amount against the committed pool)
  instead of being lost. Exhausted retries surface as `409 Conflict` on the API and
  a logged dead-letter hook on the consumer. Optimistic locking is enforced by the
  DB, so it holds across multiple service instances (an in-JVM lock would not).

- **Idempotency:** a bet already processed (its `betId` already persisted) is
  skipped; the unique `betId` constraint plus a catch in the consumer make
  duplicate deliveries a safe no-op, matching Kafka's at-least-once delivery.

### Formulas

- **Fixed contribution:** `amount × percentage / 100`
- **Variable contribution:** `pct = max(minPercentage, percentage − decreaseRate × currentPool)`, then `amount × pct / 100`
- **Fixed reward chance:** `chance`
- **Variable reward chance:** `100` if `currentPool ≥ poolLimit`, else `min(100, initialChance + increaseRate × currentPool)`
- **Win draw:** uniform random in `[0, 100)`; win when `draw < chance`. The random
  draw is an injectable bean, so wins/losses are deterministic in tests.

## Data model

Entities use an internal surrogate primary key (`id`) and expose a stable, unique
**business identifier** that external systems reference — so identity is decoupled
from the values clients send:

- **Bet** — id (surrogate PK), betId (unique business id), userId, jackpotId (jackpot code), amount
- **Jackpot** — id (surrogate PK), code (unique business id, the "Jackpot ID"), initialPool, currentPool, version, contributionConfig, rewardConfig
- **JackpotContribution** — betId, userId, jackpotId (code), stakeAmount, contributionAmount, currentJackpotAmount, createdAt
- **JackpotReward** — betId, userId, jackpotId (code), rewardAmount, createdAt

Seed jackpot definitions live in `application.yaml` under `jackpot.seed` (bound to
`JackpotProperties`), so they are operator-tunable without recompiling.

## H2 console

Available at **http://localhost:8080/h2-console** (JDBC URL `jdbc:h2:mem:jackpot`,
user `sa`, no password) to inspect the tables.

## Tests

- `ContributionStrategyTest` / `RewardStrategyTest` — the contribution and reward
  math, including the variable floor, the variable chance crossing the pool limit,
  and the 100% cap.
- `JackpotServiceTest` — win pays out the pool and resets it; loss leaves the pool
  untouched; evaluating an unknown bet fails.
- `JackpotRetryTest` — a transient optimistic-lock failure is retried, not propagated.
- `JackpotConcurrencyTest` — 10 threads contributing to the same jackpot lose no
  updates (final pool == sum of contributions).
- `JackpotPersistenceTest` — small per-unit rates (e.g. `0.0001`) survive a JPA
  round-trip (guards a `DECIMAL` scale regression).
- `HometaskApplicationTests` — Spring context loads.
