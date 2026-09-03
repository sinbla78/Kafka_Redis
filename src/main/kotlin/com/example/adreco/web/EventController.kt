package com.example.adreco.web

import com.example.adreco.domain.AdEvent
import com.example.adreco.domain.AdEventType
import com.example.adreco.kafka.AdEventProducer
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

data class AdEventRequest(
    val userId: String,
    val adId: String,
    val category: String,
    val type: AdEventType,
)

@RestController
@RequestMapping("/api/events")
class EventController(
    private val producer: AdEventProducer,
) {

    /** 광고 노출/클릭 이벤트 수집 → Kafka 발행. */
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun collect(@RequestBody request: AdEventRequest): Map<String, String> {
        val event = AdEvent(
            userId = request.userId,
            adId = request.adId,
            category = request.category,
            type = request.type,
        )
        producer.publish(event)
        return mapOf("status" to "accepted")
    }
}
