package com.kafkademo.infrastructure

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("app.kafka")
data class AppProperties(
    val topic: String
)
