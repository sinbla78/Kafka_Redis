# Kafka_Redis — 실시간 광고 추천 서비스

Kafka + Redis로 만드는 최소 광고 추천 파이프라인.
백엔드에서 신기술(Kafka Streams-lite 집계, Redis ZSET 랭킹)을 실습하는 스테이지 프로젝트.

## 아키텍처

```
[클라이언트]
    │  POST /api/events   (노출 / 클릭)
    ▼
[EventController] ──► [AdEventProducer] ──► Kafka topic: ad-events
                                              │  (key = adId, 파티션 3)
                                              ▼
                                   [AdEventConsumer] group: adreco-aggregator
                                              │
                                              ▼
                                   [AdAggregationService] ──► Redis
                                        ├─ ad:impressions:{adId}     INCR
                                        ├─ ad:clicks:{adId}          INCR
                                        ├─ ad:rank:global            ZINCRBY (노출 1 / 클릭 5)
                                        ├─ ad:rank:cat:{category}    ZINCRBY
                                        ├─ user:interest:{userId}    ZINCRBY (카테고리 선호)
                                        └─ user:clicked:{userId}     SADD

[RecommendationController] ──► [RecommendationService] ──► Redis 조회
    GET /api/recommendations?userId=  →  유저 선호 카테고리 상위 → 랭킹에서 후보 수집
                                          → 이미 클릭한 광고 제외 → 부족하면 전역 랭킹 백필
    GET /api/ads/ranking?category=     →  ZREVRANGE
    GET /api/ads/{adId}/stats          →  노출 / 클릭 / CTR
```

## 스택

- Kotlin 1.9 / Spring Boot 3.5 / Java 21
- spring-kafka, spring-data-redis (Lettuce)
- Kafka 3.9 (KRaft, Zookeeper 없음), Redis 7.4
- Gradle 8.14 (wrapper 포함)

## 실행

### 1. 인프라 (Docker Compose)

```bash
docker compose up -d kafka redis kafka-ui
```

| 서비스     | 주소                    |
|-----------|------------------------|
| Kafka     | localhost:9092         |
| Redis     | localhost:6380         |
| Kafka UI  | http://localhost:8081  |

> Redis는 로컬에 이미 6379를 쓰는 경우가 많아 host 포트를 **6380**으로 매핑했다.
> 로컬 Redis(6379)를 그대로 쓰고 싶으면 `REDIS_PORT=6379`로 실행.

### 2. 앱

로컬 실행:

```bash
./gradlew bootRun
```

또는 컨테이너까지 한 번에:

```bash
docker compose --profile app up -d --build
```

## API 사용 예시

```bash
# 노출 이벤트
curl -XPOST localhost:8080/api/events -H 'Content-Type: application/json' \
  -d '{"userId":"u1","adId":"ad-100","category":"sports","type":"IMPRESSION"}'

# 클릭 이벤트
curl -XPOST localhost:8080/api/events -H 'Content-Type: application/json' \
  -d '{"userId":"u1","adId":"ad-100","category":"sports","type":"CLICK"}'

# 유저 추천
curl 'localhost:8080/api/recommendations?userId=u1&limit=5'

# 카테고리 랭킹
curl 'localhost:8080/api/ads/ranking?category=sports&limit=10'

# 전역 랭킹
curl 'localhost:8080/api/ads/ranking?limit=10'

# 광고 통계
curl 'localhost:8080/api/ads/ad-100/stats'
```

## 테스트

```bash
./gradlew test
```

추천 병합/CTR 로직은 인프라 없이 도는 순수 단위 테스트(`RecommendationServiceTest`)로 커버.

## 정리

```bash
docker compose --profile app down -v
```
