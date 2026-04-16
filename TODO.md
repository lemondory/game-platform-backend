# 작업 목록

> 최종 갱신: 2026-04-14

## 범례
- ✅ 완료
- 🔧 진행 중 / 부분 완성
- ⬜ 미시작
- 🔗 선행 작업 있음

---

## Phase 1 — 기반 완성 (auth-service, player-service)

### auth-service

#### 도메인 / 아키텍처
- ✅ Clean Architecture 패키지 구조 (presentation / application / domain / infrastructure)
- ✅ 도메인 모델: `User`, `Token` (Value Class 활용)
- ✅ 도메인 서비스: `TokenDomainService` (TTL 계산)
- ✅ 포트 인터페이스: `LoginUseCase`, `LogoutUseCase`, `UserRepository`, `TokenStore`
- ✅ JPA 어댑터: `UserJpaEntity`, `UserJpaRepository`, `UserRepositoryAdapter`
- ✅ Redis 어댑터: `RedisTokenStore`
- ✅ 애플리케이션 서비스: `AuthApplicationService`
- ✅ 컨트롤러: `AuthController` (POST /login, POST /logout)

#### 미완성 항목
- ✅ **JWT 구현** — `JwtTokenProvider` (Spring OAuth2 Jose / Nimbus)
- ✅ **Spring Security 설정** — `SecurityConfig`, `JwtAuthenticationFilter`, `JwtConfig`
- ✅ **회원가입 API** — `RegisterUseCase`, `RegisterCommand`, `POST /register`
- ✅ **Token Refresh API** — `RefreshTokenUseCase`, `POST /refresh` (Refresh Token Rotation)
- ✅ **Flyway migration** — `V1__create_users_table.sql`
- ✅ **ArchUnit 레이어 테스트** — 레이어 의존성 + Domain 무의존성 검증
- ⬜ **통합 테스트** — Testcontainers (PostgreSQL + Redis)
  - `AuthController` 슬라이스 테스트
  - `UserRepositoryAdapter` 통합 테스트

---

### player-service

#### 도메인 / 아키텍처
- ✅ CQRS 패키지 구조 (command / query 분리)
- ✅ 도메인 모델: `Player` (Value Class: `PlayerId`, `UserId`, `Nickname`, `Level`, `Experience`)
- ✅ 도메인 이벤트: `PlayerCreatedEvent`
- ✅ 포트 인터페이스: `PlayerCommandUseCase`, `PlayerQueryUseCase`, `PlayerCommandRepository`, `PlayerQueryRepository`
- ✅ Command Handler: `CreatePlayerCommandHandler`, `GainExperienceCommandHandler`
- ✅ Query Handler: `GetPlayerQueryHandler`
- ✅ CQRS 파사드: `PlayerApplicationService`
- ✅ JPA 어댑터 (쓰기): `PlayerCommandRepositoryAdapter`
- ✅ JPA 어댑터 (읽기): `PlayerQueryRepositoryAdapter`
- ✅ 컨트롤러: `PlayerController` (POST /players, GET /players/{id})

#### 미완성 항목
- ✅ **Flyway migration** — `V1__create_players_table.sql`
- ✅ **ArchUnit 레이어 테스트** — 레이어 의존성 + CommandHandler `@Transactional` 검증
- ⬜ **인벤토리 도메인** — `Inventory`, `Item` 모델 + CQRS 구조 추가
- ⬜ **Redis 캐시** — `GetPlayerQueryHandler`에 캐시 레이어 추가 (`@Cacheable` 또는 수동)
- ⬜ **PlayerCreatedEvent 발행** — `ApplicationEventPublisher` 또는 Kafka 연동
  - 현재 `CreatePlayerCommandHandler`에 `TODO` 표시
- ⬜ **통합 테스트** — Testcontainers (PostgreSQL)

---

## Phase 2 — 신규 서비스 구현

### ranking-service ✅
- ✅ 멀티 모듈에 `ranking-service` 추가
- ✅ Clean Architecture 패키지 구조 생성
- ✅ 도메인 모델: `RankingEntry`, `LeaderBoard`
- ✅ Redis Sorted Set 어댑터 (`RedisRankingRepository`)
  - `ZADD` — `upsertScore` (닉네임 변경 대비 기존 member 제거 후 재삽입)
  - `ZREVRANK` — `findRank` (1-based 순위 반환)
  - `ZREVRANGE WITHSCORES` — `findTopN`
  - `ZCARD` — `countTotal`
- ✅ API: `PUT /rankings/{playerId}/score`, `GET /rankings/top`, `GET /rankings/{playerId}/rank`
- ⬜ player-service `GainExperienceCommand` 처리 시 랭킹 자동 갱신 연동

### notification-service ✅
- ✅ 멀티 모듈에 `notification-service` 추가
- ✅ Kafka Consumer 설정 (`NotificationEventConsumer`)
  - `PlayerCreatedEvent` → 웰컴 알림
  - `RankingUpdatedEvent` → 순위 변동 알림
  - `PlayerLevelUpEvent` → 레벨업 알림
- ✅ 알림 도메인 모델: `Notification`, `NotificationType`
- ✅ JPA 저장 + Flyway migration + 조회/읽음 처리 API
- ✅ Kafka 토픽 설정 (`application.yml`)
- ⬜ SSE 또는 WebSocket 실시간 푸시 (선택)

### gateway ✅
- ✅ 멀티 모듈에 `gateway` 추가 (WebFlux/Netty 기반)
- ✅ Spring Cloud Gateway 라우팅 (4개 서비스)
- ✅ JWT 검증 GlobalFilter (`JwtAuthenticationFilter`) — `X-User-Id` 헤더 하위 서비스 전달
- ✅ Resilience4j Circuit Breaker 설정 (서비스별 `application.yml`)
- ✅ Fallback 컨트롤러 (Circuit Open 시 503 응답)
- ⬜ Rate Limiting (Redis 기반 `RequestRateLimiter`)

---

## Phase 3 — 신뢰성 / 분산 패턴

### Saga 패턴 (Choreography) ⬜
- ⬜ Kafka 토픽 설계
  - `player.created` / `player.creation.failed`
  - `ranking.updated` / `ranking.update.failed`
- ⬜ 각 서비스의 Kafka Producer/Consumer 설정
- ⬜ 보상 트랜잭션(Compensating Transaction) 구현

### Redis Redlock ⬜
- ⬜ `RedissonClient` 의존성 추가
- ⬜ 중복 요청 방지가 필요한 곳에 적용
  - 예: `CreatePlayerCommandHandler` — 동일 userId 중복 생성 방지

### Resilience4j (서비스 간 호출) ⬜
- ⬜ 서비스 간 RestClient 또는 WebClient 설정
- ⬜ CircuitBreaker 설정 (`application.yml` resilience4j 섹션)
- ⬜ Retry, TimeLimiter 정책 정의

---

## Phase 4 — 테스트 / 문서화

### ArchUnit 테스트 ⬜
- ⬜ `build.gradle.kts`에 `archunit-junit5` 의존성 추가
- ⬜ 각 서비스에 `ArchitectureTest.kt` 생성
  - Presentation이 Domain을 직접 참조하지 않는지 검증
  - Infrastructure가 Presentation을 참조하지 않는지 검증
  - Domain이 외부 레이어에 의존하지 않는지 검증

### 문서화 ⬜
- ⬜ 아키텍처 다이어그램 (PlantUML 또는 Mermaid)
- ⬜ ADR (Architecture Decision Records) — `/docs/adr/`
  - ADR-001: 멀티 모듈 구조 선택 이유
  - ADR-002: CQRS 적용 범위 결정
  - ADR-003: JWT 라이브러리 선택
- ⬜ 장애 대응 Runbook — `/docs/runbook/`
  - Redis 장애 시 대응
  - DB 연결 장애 시 대응

---

## 기술 부채 / 개선 사항
- 루트 `src/` 디렉토리 삭제 (Spring Initializr 잔재)
- `auth-service`와 `player-service` 간 `UserId` Value Class 중복 → `common` 모듈 분리 검토
- `RedisTokenStore.findByValue()` TODO 구현 (현재 `UnsupportedOperationException`)
- `application.yml` secret 관리 → Vault 또는 환경변수 명세 정리
