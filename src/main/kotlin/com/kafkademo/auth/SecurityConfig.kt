package com.kafkademo.auth

import com.nimbusds.jose.jwk.source.ImmutableSecret
import com.nimbusds.jose.proc.SecurityContext
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.web.server.ServerHttpSecurity
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService
import org.springframework.security.core.userdetails.User
import org.springframework.security.crypto.factory.PasswordEncoderFactories
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter
import org.springframework.security.web.server.SecurityWebFilterChain
import reactor.core.publisher.Flux
import java.nio.charset.StandardCharsets
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

@Configuration
@EnableMethodSecurity
class SecurityConfig(
    private val jwtProps: JwtProps
) {
    @Bean
    fun passwordEncoder(): PasswordEncoder =
        PasswordEncoderFactories.createDelegatingPasswordEncoder()

    @Bean
    fun users(pe: PasswordEncoder) = MapReactiveUserDetailsService(
        User.withUsername("admin").password(pe.encode("admin123")).roles("ADMIN").build(),
        User.withUsername("user").password(pe.encode("user123")).roles("USER").build()
    )

    @Bean
    fun secretKey(): SecretKey =
        SecretKeySpec(jwtProps.secret.toByteArray(StandardCharsets.UTF_8), "HmacSHA256")

    @Bean
    fun jwtDecoder(key: SecretKey): ReactiveJwtDecoder =
        NimbusReactiveJwtDecoder.withSecretKey(key)
            .macAlgorithm(MacAlgorithm.HS256) // важно зафиксировать alg
            .build()

    @Bean
    fun jwtEncoder(key: SecretKey): JwtEncoder =
        NimbusJwtEncoder(ImmutableSecret<SecurityContext>(key))

    @Bean
    fun jwtAuthConverter(): ReactiveJwtAuthenticationConverter {
        val delegate = JwtGrantedAuthoritiesConverter().apply {
            setAuthoritiesClaimName("roles")
            setAuthorityPrefix("ROLE_")
        }
        return ReactiveJwtAuthenticationConverter().apply {
            setJwtGrantedAuthoritiesConverter { jwt ->
                val authorities = delegate.convert(jwt) ?: emptyList()
                Flux.fromIterable(authorities) // <-- ключевая правка
            }
        }
    }

    @Bean
    fun filterChain(
        http: ServerHttpSecurity,
        decoder: ReactiveJwtDecoder,
        authConverter: ReactiveJwtAuthenticationConverter
    ): SecurityWebFilterChain =
        http
            .csrf { it.disable() }
            .authorizeExchange {
                it.pathMatchers("/auth/login", "/auth/me", "/users").permitAll()
                it.anyExchange().authenticated()
            }
            .oauth2ResourceServer { rs ->
                rs.jwt { jwt ->
                    jwt.jwtDecoder(decoder)
                    jwt.jwtAuthenticationConverter(authConverter)
                }
            }
            .build()
}
