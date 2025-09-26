package com.kafkademo.messaging

import com.kafkademo.infrastructure.AppProperties
import kotlinx.coroutines.future.await
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

@Component
class UserEventsProducer(
    private val template: KafkaTemplate<String, UserCreatedEvent>,
    private val props: AppProperties
) {
    private val log = LoggerFactory.getLogger(javaClass)

    suspend fun publish(event: UserCreatedEvent) {
        template.send(props.topic, event).await()
        log.info("Produced to topic='{}': {}", props.topic, event)
    }
}