package com.kafkademo.web.dto

import jakarta.validation.constraints.NotBlank

data class CreateUserRequest(
    @field:NotBlank val firstName: String,
    @field:NotBlank val lastName: String
)