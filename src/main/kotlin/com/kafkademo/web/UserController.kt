package com.kafkademo.web

import com.kafkademo.domain.FullName
import com.kafkademo.service.UserService
import com.kafkademo.web.dto.CreateUserRequest
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/users")
class UserController(private val userService: UserService) {
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PreAuthorize("isAuthenticated()")
    suspend fun create(@RequestBody @Valid body: CreateUserRequest) {
        userService.register(FullName(body.firstName, body.lastName))
    }

    @PostMapping("/admin")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PreAuthorize("hasRole('ADMIN')")
    suspend fun createAdmin(@RequestBody @Valid body: CreateUserRequest) {
        userService.register(FullName(body.firstName, body.lastName + "-admin"))
    }
}