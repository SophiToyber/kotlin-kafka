package com.kafkademo.auth

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties("app.security.jwt")
data class JwtProps(
    val secret: String,
    val issuer: String,
    val ttl: Duration
)