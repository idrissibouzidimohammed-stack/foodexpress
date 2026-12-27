package ma.ensam.foodexpress.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * S-01 / S-03: Validates Clerk JWT on all protected routes.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(ex -> ex
                        .pathMatchers(org.springframework.http.HttpMethod.GET, "/core/api/v1/restaurants/**").permitAll()
                        .pathMatchers("/core/api/**").authenticated()

                        .pathMatchers(org.springframework.http.HttpMethod.GET, "/foodexpress-core/api/v1/restaurants/**").permitAll()

                        .pathMatchers("/foodexpress-core/api/**").authenticated()

                        .pathMatchers("/actuator/health", "/actuator/prometheus", "/core/**", "/foodexpress-core/index", "/foodexpress-core/login", "/foodexpress-core/restaurants/**", "/foodexpress-core/dashboard/**", "/foodexpress-core/tracking/**", "/foodexpress-core/export/**", "/ws/**", "/foodexpress-core/ws/**").permitAll()
                        .pathMatchers("/api/v1/**").authenticated()
                        .anyExchange().permitAll()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .build();
    }
}
