package com.example.adreco.kafka

import com.example.adreco.domain.AdEvent
import com.example.adreco.service.AdAggregationService
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class AdEventConsumer(
    private val aggregationService: AdAggregationService,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @KafkaListener(
        topics = ["\${adreco.topic.ad-events}"],
        groupId = "\${spring.kafka.consumer.group-id}",
    )
    fun onAdEvent(event: AdEvent) {
        log.debug("ad-event 수신 {}", event)
        aggregationService.apply(event)
    }
}
