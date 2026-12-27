package ma.ensam.foodexpress.core.ejb;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensam.foodexpress.contracts.constants.Roles;
import ma.ensam.foodexpress.contracts.enums.RestaurantPlan;
import ma.ensam.foodexpress.core.domain.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * D-11: Loads demo dataset on first startup:
 * - 30 restaurants
 * - 400 dishes (Plats)
 * - 300 clients
 * - 1 account per role (7 roles)
 * - Reference tables: allergens, zones, cuisines, promo codes
 */
@Singleton
@Startup
public class DataSeederStartup {
    private static final Logger LOG = LoggerFactory.getLogger(DataSeederStartup.class);

    @PersistenceContext(unitName = "foodexpressPU")
    private EntityManager em;

    @PostConstruct
    public void seedIfEmpty() {
        Long count = em.createQuery("SELECT COUNT(r) FROM Restaurant r", Long.class).getSingleResult();
        if (count > 0) {
            LOG.info("Seed data already present ({} restaurants). Skipping.", count);
            return;
        }
        LOG.info("Loading FoodExpress demo dataset (D-11)...");

        List<Allergen> allergens = List.of(
                new Allergen("GLUTEN", "Gluten"),
                new Allergen("ARACHIDES", "Arachides"),
                new Allergen("LAIT", "Lait / Lactose"),
                new Allergen("FRUITS_A_COQUE", "Fruits a coque"),
                new Allergen("OEUFS", "Oeufs"),
                new Allergen("CRUSTACES", "Crustaces")
        );
        allergens.forEach(em::persist);

        List<DeliveryZone> zones = List.of(
                new DeliveryZone("Z-CENTRE", "Centre-Ville / Hamria", new BigDecimal("12.00")),
                new DeliveryZone("Z-MARJANE", "Marjane / ENSAM", new BigDecimal("15.00")),
                new DeliveryZone("Z-MEDINA", "Ancienne Medina", new BigDecimal("18.00")),
                new DeliveryZone("Z-TOULAL", "Toulal / Oued Fes", new BigDecimal("20.00"))
        );
        zones.forEach(em::persist);

        List<CuisineCategory> cuisines = List.of(
                new CuisineCategory("Marocaine"),
                new CuisineCategory("Italienne"),
                new CuisineCategory("Japonaise"),
                new CuisineCategory("Burgers"),
                new CuisineCategory("Libanaise"),
                new CuisineCategory("Patisserie")
        );
        cuisines.forEach(em::persist);

        // 1 account per role
        String[][] roleUsers = {
                {"admin@foodexpress.local", "Amina Admin", Roles.ADMIN},
                {"resto@foodexpress.local", "Rachid Restaurateur", Roles.RESTAURATEUR},
                {"livreur@foodexpress.local", "Karim Livreur", Roles.LIVREUR},
                {"dispatcher@foodexpress.local", "Dounia Dispatcher", Roles.DISPATCHER},
                {"support@foodexpress.local", "Salma Support", Roles.SUPPORT},
                {"comptable@foodexpress.local", "Omar Comptable", Roles.COMPTABLE},
                {"client@foodexpress.local", "Yasmine Client", Roles.CLIENT}
        };
        for (String[] ru : roleUsers) {
            UserAccount u = new UserAccount();
            u.setKeycloakSubject("seed-" + ru[2].toLowerCase());
            u.setEmail(ru[0]);
            u.setFullName(ru[1]);
            u.setRole(ru[2]);
            u.setPhone("+212600000000");
            u.setDefaultAddress(new Address("Av. Mohammed V", "Meknes", "50000", 33.8935, -5.5473));
            if (Roles.CLIENT.equals(ru[2])) {
                u.setDeclaredAllergens(Set.of(allergens.get(1))); // peanuts allergy for RM-02 demo
            }
            em.persist(u);
        }

        // 300 clients (D-11)
        for (int i = 1; i <= 299; i++) {
            UserAccount c = new UserAccount();
            c.setKeycloakSubject("seed-client-" + i);
            c.setEmail("client" + i + "@foodexpress.local");
            c.setFullName("Client Demo " + i);
            c.setRole(Roles.CLIENT);
            c.setPhone("+2126" + String.format("%08d", i));
            c.setDefaultAddress(new Address("Rue " + i, "Meknes", "50000", 33.88 + (i % 10) * 0.005, -5.55 + (i % 10) * 0.005));
            em.persist(c);
        }

        // 30 restaurants (D-11)
        List<Restaurant> restaurants = new ArrayList<>();
        RestaurantPlan[] plans = RestaurantPlan.values();
        for (int i = 1; i <= 30; i++) {
            Restaurant r = new Restaurant();
            r.setName("Restaurant FoodExpress #" + i + " - " + cuisines.get(i % cuisines.size()).getName());
            r.setOwnerEmail("resto@foodexpress.local");
            r.setZone(zones.get(i % zones.size()));
            r.setCuisine(cuisines.get(i % cuisines.size()));
            r.setAddress(new Address("Boulevard " + i, "Meknes", "50000", 33.89 + (i % 5) * 0.004, -5.54 - (i % 5) * 0.004));
            r.setPlan(plans[i % plans.length]);
            r.setOpeningHours("10:00 - 23:30");
            r.setCapacityPerSlot(8 + (i % 6));
            r.setAvgPrepMinutes(18 + (i % 15));
            r.setRating(BigDecimal.valueOf(3.8 + (i % 12) * 0.1).setScale(2, java.math.RoundingMode.HALF_UP));
            em.persist(r);
            restaurants.add(r);

            // Default preparation slot for RM-01 / F-08
            PreparationSlot slot = new PreparationSlot();
            slot.setRestaurant(r);
            slot.setSlotStart(Instant.now().plus(1, ChronoUnit.HOURS));
            slot.setSlotEnd(Instant.now().plus(2, ChronoUnit.HOURS));
            slot.setMaxCapacity(r.getCapacityPerSlot());
            em.persist(slot);
        }

        // 400 dishes (Plats) across 30 restaurants (D-11)
        for (int i = 1; i <= 400; i++) {
            Plat p = new Plat();
            p.setRestaurant(restaurants.get(i % restaurants.size()));
            p.setName("Plat Special #" + i);
            p.setDescription("Preparation fraiche du chef — recette #" + i);
            p.setPrice(BigDecimal.valueOf(35 + (i % 12) * 10).setScale(2, java.math.RoundingMode.HALF_UP));
            p.setDailySpecial(i % 10 == 0);
            if (i % 20 == 0) {
                p.setRemainingStock(1); // Useful for RM-07 concurrency demo!
            }
            if (i % 7 == 0) {
                p.setAllergens(Set.of(allergens.get(1))); // peanuts for RM-02 demo
            }
            em.persist(p);
        }

        // Promo codes (RM-06)
        PromoCode welcome = new PromoCode();
        welcome.setCode("WELCOME20");
        welcome.setDiscountAmount(new BigDecimal("20.00"));
        welcome.setMinimumOrderAmount(new BigDecimal("60.00"));
        welcome.setMaxUses(1);
        welcome.setExpiresAt(Instant.now().plus(90, ChronoUnit.DAYS));
        em.persist(welcome);

        LOG.info("Seed completed: 30 restaurants, 400 dishes, 300 clients, 7 role accounts.");
    }
}
