package com.example.adreco.service

/** Redis 키 네이밍을 한 곳에서 관리한다. */
object RedisKeys {
    fun impressions(adId: String) = "ad:impressions:$adId"
    fun clicks(adId: String) = "ad:clicks:$adId"

    const val RANK_GLOBAL = "ad:rank:global"
    fun rankByCategory(category: String) = "ad:rank:cat:$category"

    fun userInterest(userId: String) = "user:interest:$userId"
    fun userClicked(userId: String) = "user:clicked:$userId"
}
