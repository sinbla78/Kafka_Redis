package com.example.adreco.domain

import java.time.Instant

enum class AdEventType {
    IMPRESSION,
    CLICK,
}

/**
 * 광고 노출/클릭 원본 이벤트. API로 들어와 Kafka(topic: ad-events)로 실린다.
 */
data class AdEvent(
    val userId: String,
    val adId: String,
    val category: String,
    val type: AdEventType,
    val occurredAt: Instant = Instant.now(),
)
