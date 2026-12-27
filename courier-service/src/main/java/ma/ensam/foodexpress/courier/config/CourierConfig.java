package ma.ensam.foodexpress.courier.config;

import ma.ensam.foodexpress.courier.domain.Courier;
import ma.ensam.foodexpress.courier.repo.CourierRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class CourierConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(c -> c.disable())
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/actuator/health", "/actuator/prometheus", "/v3/api-docs/**", "/swagger-ui/**").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()))
                .build();
    }

    /** D-11: Seed 40 couriers on first startup */
    @Bean
    CommandLineRunner seedCouriers(CourierRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            String[] zones = {"Z-CENTRE", "Z-MARJANE", "Z-MEDINA", "Z-TOULAL"};
            String[] vehicles = {"VELO", "SCOOTER", "VOITURE"};
            for (int i = 1; i <= 40; i++) {
                Courier c = new Courier();
                c.setEmail(i == 1 ? "livreur@foodexpress.local" : "livreur" + i + "@foodexpress.local");
                c.setFullName("Livreur FoodExpress #" + i);
                c.setZoneCode(zones[i % zones.length]);
                c.setVehicleType(vehicles[i % vehicles.length]);
                c.setLatitude(33.89 + (i % 8) * 0.004);
                c.setLongitude(-5.54 - (i % 8) * 0.004);
                repo.save(c);
            }
        };
    }
}
