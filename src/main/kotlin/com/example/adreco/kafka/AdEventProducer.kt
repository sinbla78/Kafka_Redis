package com.example.adreco.kafka

import com.example.adreco.config.AdrecoProperties
import com.example.adreco.domain.AdEvent
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

@Component
class AdEventProducer(
    private val kafkaTemplate: KafkaTemplate<String, AdEvent>,
    private val properties: AdrecoProperties,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    /** adId를 파티션 키로 사용해 같은 광고의 이벤트 순서를 보장한다. */
    fun publish(event: AdEvent) {
        kafkaTemplate.send(properties.topic.adEvents, event.adId, event)
            .whenComplete { result, ex ->
                if (ex != null) {
                    log.error("ad-event 발행 실패: {}", event, ex)
                } else {
                    log.debug("ad-event 발행 offset={} {}", result.recordMetadata.offset(), event)
                }
            }
    }
}
