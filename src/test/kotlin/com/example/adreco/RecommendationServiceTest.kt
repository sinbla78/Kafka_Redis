package com.example.adreco

import com.example.adreco.service.RankedAd
import com.example.adreco.service.RecommendationService.Companion.ctr
import com.example.adreco.service.RecommendationService.Companion.mergeCandidates
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class RecommendationServiceTest {

    @Test
    fun `ctr는 노출이 0이면 0을 반환한다`() {
        assertThat(ctr(impressions = 0, clicks = 0)).isEqualTo(0.0)
        assertThat(ctr(impressions = 10, clicks = 2)).isEqualTo(0.2)
    }

    @Test
    fun `클릭한 광고는 추천에서 제외한다`() {
        val category = listOf(RankedAd("ad-1", 10.0), RankedAd("ad-2", 8.0), RankedAd("ad-3", 5.0))

        val result = mergeCandidates(
            categoryCandidates = listOf(category),
            globalCandidates = emptyList(),
            clicked = setOf("ad-2"),
            limit = 5,
        )

        assertThat(result.map { it.adId }).containsExactly("ad-1", "ad-3")
    }

    @Test
    fun `후보가 부족하면 전역 랭킹으로 채운다`() {
        val category = listOf(RankedAd("ad-1", 10.0))
        val global = listOf(RankedAd("ad-1", 10.0), RankedAd("ad-9", 3.0), RankedAd("ad-8", 2.0))

        val result = mergeCandidates(
            categoryCandidates = listOf(category),
            globalCandidates = global,
            clicked = emptySet(),
            limit = 3,
        )

        assertThat(result.map { it.adId }).containsExactly("ad-1", "ad-9", "ad-8")
    }

    @Test
    fun `여러 카테고리에 등장하면 더 높은 점수를 취한다`() {
        val sports = listOf(RankedAd("ad-1", 4.0))
        val news = listOf(RankedAd("ad-1", 9.0), RankedAd("ad-2", 1.0))

        val result = mergeCandidates(
            categoryCandidates = listOf(sports, news),
            globalCandidates = emptyList(),
            clicked = emptySet(),
            limit = 5,
        )

        assertThat(result).containsExactly(RankedAd("ad-1", 9.0), RankedAd("ad-2", 1.0))
    }
}
