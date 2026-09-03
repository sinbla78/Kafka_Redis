package com.example.adreco.service

import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service

data class RankedAd(val adId: String, val score: Double)

data class AdStats(
    val adId: String,
    val impressions: Long,
    val clicks: Long,
    val ctr: Double,
)

@Service
class RecommendationService(
    private val redis: StringRedisTemplate,
) {
    private val zset get() = redis.opsForZSet()

    /** 카테고리별 상위 광고 랭킹. */
    fun topAdsByCategory(category: String, limit: Long): List<RankedAd> =
        rangeWithScores(RedisKeys.rankByCategory(category), limit)

    /** 전역 상위 광고 랭킹. */
    fun topAdsGlobal(limit: Long): List<RankedAd> =
        rangeWithScores(RedisKeys.RANK_GLOBAL, limit)

    /**
     * 유저 추천: 선호 카테고리 상위에서 후보를 모으고, 이미 클릭한 광고는 제외한다.
     * 후보가 부족하면 전역 랭킹으로 채운다.
     */
    fun recommendFor(userId: String, limit: Long): List<RankedAd> {
        val clicked = redis.opsForSet().members(RedisKeys.userClicked(userId)).orEmpty()
        val topCategories = zset.reverseRange(RedisKeys.userInterest(userId), 0, 2).orEmpty()

        val categoryCandidates = topCategories.map { category ->
            rangeWithScores(RedisKeys.rankByCategory(category), limit * 2)
        }
        val globalCandidates = rangeWithScores(RedisKeys.RANK_GLOBAL, limit * 2)

        return mergeCandidates(categoryCandidates, globalCandidates, clicked, limit.toInt())
    }

    fun stats(adId: String): AdStats {
        val impressions = redis.opsForValue().get(RedisKeys.impressions(adId))?.toLong() ?: 0L
        val clicks = redis.opsForValue().get(RedisKeys.clicks(adId))?.toLong() ?: 0L
        return AdStats(adId, impressions, clicks, ctr(impressions, clicks))
    }

    private fun rangeWithScores(key: String, limit: Long): List<RankedAd> =
        zset.reverseRangeWithScores(key, 0, limit - 1)
            .orEmpty()
            .map { RankedAd(it.value ?: "", it.score ?: 0.0) }

    companion object {
        fun ctr(impressions: Long, clicks: Long): Double =
            if (impressions == 0L) 0.0 else clicks.toDouble() / impressions

        /**
         * 카테고리 후보들을 점수 기준으로 합치고, 클릭한 광고는 제외한다.
         * 부족하면 전역 후보로 채운 뒤 상위 limit개를 반환한다.
         */
        fun mergeCandidates(
            categoryCandidates: List<List<RankedAd>>,
            globalCandidates: List<RankedAd>,
            clicked: Set<String>,
            limit: Int,
        ): List<RankedAd> {
            val merged = LinkedHashMap<String, Double>()
            for (candidates in categoryCandidates) {
                for (ad in candidates) {
                    if (ad.adId in clicked) continue
                    merged.merge(ad.adId, ad.score) { a, b -> maxOf(a, b) }
                }
            }
            if (merged.size < limit) {
                for (ad in globalCandidates) {
                    if (ad.adId in clicked || ad.adId in merged) continue
                    merged[ad.adId] = ad.score
                }
            }
            return merged.entries
                .sortedByDescending { it.value }
                .take(limit)
                .map { RankedAd(it.key, it.value) }
        }
    }
}
