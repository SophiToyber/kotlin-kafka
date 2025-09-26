package com.kafkademo.messaging


data class UserCreatedEvent(
    val firstName: String,
    val lastName: String
)