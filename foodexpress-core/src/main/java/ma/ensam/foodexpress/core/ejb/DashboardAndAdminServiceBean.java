package ma.ensam.foodexpress.core.ejb;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensam.foodexpress.core.domain.Order;
import ma.ensam.foodexpress.core.domain.Restaurant;
import ma.ensam.foodexpress.core.domain.RestaurantDelegation;
import ma.ensam.foodexpress.core.security.Audited;

import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * F-30..F-35: Dashboard KPIs and temporary restaurant delegation (1 to 30 days).
 */
@Stateless
public class DashboardAndAdminServiceBean {

    @PersistenceContext(unitName = "foodexpressPU")
    private EntityManager em;

    public Map<String, Object> computeKpis() {
        Map<String, Object> kpis = new LinkedHashMap<>();
        Long totalOrders = em.createQuery("SELECT COUNT(o) FROM Order o", Long.class).getSingleResult();
        Long totalRestaurants = em.createQuery("SELECT COUNT(r) FROM Restaurant r", Long.class).getSingleResult();
        Long totalClients = em.createQuery("SELECT COUNT(u) FROM UserAccount u WHERE u.role = 'CLIENT'", Long.class).getSingleResult();
        Double avgOrder = em.createQuery("SELECT COALESCE(AVG(o.totalAmount), 0) FROM Order o", Double.class).getSingleResult();
        Double avgRating = em.createQuery("SELECT COALESCE(AVG(r.rating), 0) FROM Restaurant r", Double.class).getSingleResult();

        List<Order> delivered = em.createQuery(
                "SELECT o FROM Order o WHERE o.deliveredAt IS NOT NULL", Order.class).getResultList();
        long withPromise = delivered.stream().filter(o -> o.getPromisedAt() != null).count();
        long late = delivered.stream()
                .filter(o -> o.getPromisedAt() != null && o.getDeliveredAt().isAfter(o.getPromisedAt()))
                .count();
        double lateRate = withPromise == 0 ? 0 : Math.round(late * 1000.0 / withPromise) / 10.0;
        double avgMinutes = delivered.stream()
                .mapToLong(o -> Duration.between(o.getCreatedAt(), o.getDeliveredAt()).toMinutes())
                .average().orElse(0);

        kpis.put("totalOrders", totalOrders);
        kpis.put("totalRestaurants", totalRestaurants);
        kpis.put("totalClients", totalClients);
        kpis.put("avgBasketMad", Math.round(avgOrder * 100.0) / 100.0);
        kpis.put("avgRating", Math.round(avgRating * 100.0) / 100.0);
        kpis.put("lateRatePercent", lateRate);
        kpis.put("avgDeliveryMinutes", Math.round(avgMinutes));
        return kpis;
    }

    @Audited(action = "CREATE_DELEGATION", entity = "RestaurantDelegation")
    public RestaurantDelegation delegateRestaurant(Long restaurantId, String ownerEmail,
                                                   String delegateEmail, LocalDate start, LocalDate end) {
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        if (days < 1 || days > 30) {
            throw new IllegalArgumentException("F-35: La delegation doit durer entre 1 et 30 jours.");
        }
        Restaurant r = em.find(Restaurant.class, restaurantId);
        if (r == null || !r.getOwnerEmail().equalsIgnoreCase(ownerEmail)) {
            throw new SecurityException("Seul le proprietaire peut deleguer la gestion de son restaurant.");
        }
        RestaurantDelegation d = new RestaurantDelegation();
        d.setRestaurant(r);
        d.setOwnerEmail(ownerEmail);
        d.setDelegateEmail(delegateEmail);
        d.setStartDate(start);
        d.setEndDate(end);
        em.persist(d);
        return d;
    }
}