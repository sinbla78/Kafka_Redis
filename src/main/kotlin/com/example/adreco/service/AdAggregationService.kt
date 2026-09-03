package com.example.adreco.service

import com.example.adreco.config.AdrecoProperties
import com.example.adreco.domain.AdEvent
import com.example.adreco.domain.AdEventType
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service

/**
 * Kafka에서 받은 광고 이벤트를 Redis 실시간 집계로 반영한다.
 *  - ad:impressions:{adId} / ad:clicks:{adId} : 단순 카운터
 *  - ad:rank:global, ad:rank:cat:{category}   : 가중치 랭킹(ZSET)
 *  - user:interest:{userId}                    : 유저별 카테고리 선호(ZSET)
 *  - user:clicked:{userId}                     : 유저가 이미 클릭한 광고(SET)
 */
@Service
class AdAggregationService(
    private val redis: StringRedisTemplate,
    private val properties: AdrecoProperties,
) {
    fun apply(event: AdEvent) {
        val weight = when (event.type) {
            AdEventType.IMPRESSION -> properties.weight.impression
            AdEventType.CLICK -> properties.weight.click
        }

        val counterKey = when (event.type) {
            AdEventType.IMPRESSION -> RedisKeys.impressions(event.adId)
            AdEventType.CLICK -> RedisKeys.clicks(event.adId)
        }
        redis.opsForValue().increment(counterKey)

        val zset = redis.opsForZSet()
        zset.incrementScore(RedisKeys.RANK_GLOBAL, event.adId, weight)
        zset.incrementScore(RedisKeys.rankByCategory(event.category), event.adId, weight)
        zset.incrementScore(RedisKeys.userInterest(event.userId), event.category, weight)

        if (event.type == AdEventType.CLICK) {
            redis.opsForSet().add(RedisKeys.userClicked(event.userId), event.adId)
        }
    }
}
