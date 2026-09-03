package com.example.adreco.web

import com.example.adreco.service.AdStats
import com.example.adreco.service.RankedAd
import com.example.adreco.service.RecommendationService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class RecommendationController(
    private val recommendationService: RecommendationService,
) {

    /** 유저 맞춤 추천 광고. */
    @GetMapping("/api/recommendations")
    fun recommend(
        @RequestParam userId: String,
        @RequestParam(defaultValue = "5") limit: Long,
    ): List<RankedAd> = recommendationService.recommendFor(userId, limit)

    /** 광고 랭킹. category 지정 시 카테고리별, 없으면 전역. */
    @GetMapping("/api/ads/ranking")
    fun ranking(
        @RequestParam(required = false) category: String?,
        @RequestParam(defaultValue = "10") limit: Long,
    ): List<RankedAd> =
        if (category.isNullOrBlank()) {
            recommendationService.topAdsGlobal(limit)
        } else {
            recommendationService.topAdsByCategory(category, limit)
        }

    /** 광고별 노출/클릭/CTR 통계. */
    @GetMapping("/api/ads/{adId}/stats")
    fun stats(@PathVariable adId: String): AdStats = recommendationService.stats(adId)
}
