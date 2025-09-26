package com.kafkademo.service

import com.kafkademo.domain.FullName
import com.kafkademo.messaging.UserCreatedEvent
import com.kafkademo.messaging.UserEventsProducer
import org.springframework.stereotype.Service

@Service
class UserService(
    private val producer: UserEventsProducer
) {
    suspend fun register(name: FullName) {
        producer.publish(UserCreatedEvent(name.first, name.last))
    }
}