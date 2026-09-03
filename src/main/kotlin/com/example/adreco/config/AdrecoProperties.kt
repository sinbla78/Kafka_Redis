package com.example.adreco.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "adreco")
data class AdrecoProperties(
    val topic: Topic,
    val weight: Weight,
) {
    data class Topic(
        val adEvents: String,
    )

    data class Weight(
        val impression: Double,
        val click: Double,
    )
}
