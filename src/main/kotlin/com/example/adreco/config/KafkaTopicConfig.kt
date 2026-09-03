package com.example.adreco.config

import org.apache.kafka.clients.admin.NewTopic
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.config.TopicBuilder

@Configuration
class KafkaTopicConfig(
    private val properties: AdrecoProperties,
) {

    @Bean
    fun adEventsTopic(): NewTopic =
        TopicBuilder.name(properties.topic.adEvents)
            .partitions(3)
            .replicas(1)
            .build()
}
