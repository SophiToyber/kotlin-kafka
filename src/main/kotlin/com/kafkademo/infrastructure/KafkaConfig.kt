package com.kafkademo.infrastructure

import org.apache.kafka.clients.admin.NewTopic
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class KafkaConfig(
    private val props: AppProperties
) {

    @Bean
    fun usersCreatedTopic(): NewTopic = NewTopic(props.topic, 1, 1.toShort())

}