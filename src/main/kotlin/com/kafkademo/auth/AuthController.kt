package com.kafkademo.auth

import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.ReactiveUserDetailsService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

@RestController
@RequestMapping("/auth")
class AuthController(
    private val users: ReactiveUserDetailsService,
    private val passwordEncoder: PasswordEncoder,
    private val jwtEncoder: JwtEncoder,
    private val jwtProps: JwtProps
) {
    data class LoginRequest(val username: String, val password: String)
    data class LoginResponse(
        val accessToken: String,
        val tokenType: String = "Bearer",
        val expiresIn: Long,
        val roles: List<String>
    )

    @GetMapping("/me")
    fun me(@AuthenticationPrincipal auth: JwtAuthenticationToken?): ResponseEntity<Any> =
        if (auth == null) ResponseEntity.status(401).build()
        else ResponseEntity.ok(
            mapOf(
                "subject" to auth.name,
                "authorities" to auth.authorities.map { it.authority },
                "claims" to auth.tokenAttributes
            )
        )

    @PostMapping("/login")
    suspend fun login(@RequestBody body: LoginRequest): ResponseEntity<LoginResponse> {
        val user = users.findByUsername(body.username).awaitSingleOrNull()
            ?: return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()

        if (!passwordEncoder.matches(body.password, user.password)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()
        }

        val now = Instant.now()
        val expiresAt = now.plus(jwtProps.ttl)
        val roles = user.authorities.map { it.authority.removePrefix("ROLE_") }

        val claims = JwtClaimsSet.builder()
            .issuer(jwtProps.issuer)
            .issuedAt(now)
            .expiresAt(expiresAt)
            .subject(user.username)
            .claim("roles", roles)
            .build()

        val headers = JwsHeader.with(MacAlgorithm.HS256).build()
        val token = jwtEncoder.encode(JwtEncoderParameters.from(headers, claims)).tokenValue

        return ResponseEntity.ok(
            LoginResponse(
                accessToken = token,
                expiresIn = jwtProps.ttl.seconds,
                roles = roles
            )
        )
    }
}