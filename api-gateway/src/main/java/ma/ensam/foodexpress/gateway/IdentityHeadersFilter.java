
package ma.ensam.foodexpress.gateway;



import java.util.Collection;

import java.util.List;

import java.util.Map;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;

import org.springframework.cloud.gateway.filter.GlobalFilter;

import org.springframework.core.Ordered;

import org.springframework.http.HttpHeaders;

import org.springframework.http.server.reactive.ServerHttpRequest;

import org.springframework.http.server.reactive.ServerHttpRequestDecorator;

import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.stereotype.Component;

import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;



@Component

public class IdentityHeadersFilter implements GlobalFilter, Ordered {



    private static final List<String> ROLES = List.of(

            "ADMIN", "COMPTABLE", "SUPPORT", "DISPATCHER", "RESTAURATEUR", "LIVREUR", "CLIENT");



    @Override

    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        return exchange.getPrincipal()

                .filter(p -> p instanceof JwtAuthenticationToken)

                .map(p -> withIdentity(exchange, ((JwtAuthenticationToken) p).getToken()))

                .defaultIfEmpty(withIdentity(exchange, null))

                .flatMap(chain::filter);

    }



    private ServerWebExchange withIdentity(ServerWebExchange exchange, Jwt jwt) {

        HttpHeaders headers = new HttpHeaders();

        headers.addAll(exchange.getRequest().getHeaders());

        headers.remove("X-User-Role");

        headers.remove("X-User-Email");



        if (jwt != null) {
            String email = jwt.getClaimAsString("email");
            if (email == null || email.isBlank()) {
                email = jwt.getSubject();
            }
            if (email != null) headers.set("X-User-Email", email);

            String role = extractRole(jwt);
            if (role != null) {
                ROLES.stream().filter(r -> r.equalsIgnoreCase(role)).findFirst()
                        .ifPresent(r -> headers.set("X-User-Role", r));
            }
        }



        ServerHttpRequest request = new ServerHttpRequestDecorator(exchange.getRequest()) {

            @Override

            public HttpHeaders getHeaders() {

                return headers;

            }

        };

        return exchange.mutate().request(request).build();
    }

    private String extractRole(Jwt jwt) {
        String directRole = jwt.getClaimAsString("role");
        if (directRole != null && !directRole.isBlank()) {
            return directRole;
        }
        for (String claimName : List.of("public_metadata", "metadata")) {
            Map<String, Object> meta = jwt.getClaimAsMap(claimName);
            if (meta != null && meta.get("role") instanceof String role && !role.isBlank()) {
                return role;
            }
        }
        return null;
    }



    @Override

    public int getOrder() {

        return Ordered.HIGHEST_PRECEDENCE;

    }

}

