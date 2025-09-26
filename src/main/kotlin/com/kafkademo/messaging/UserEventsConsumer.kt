package com.kafkademo.messaging

import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class UserEventsConsumer {
    private val log = LoggerFactory.getLogger(javaClass)

    @KafkaListener(topics = ["\${app.kafka.topic}"])
    fun onMessage(event: UserCreatedEvent) {
        log.info("Hi, {} {}", event.firstName, event.lastName)
    }
}