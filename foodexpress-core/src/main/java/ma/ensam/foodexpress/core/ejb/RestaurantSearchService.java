package ma.ensam.foodexpress.core.ejb;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import ma.ensam.foodexpress.contracts.dto.PageResponseDto;
import ma.ensam.foodexpress.core.domain.*;
import ma.ensam.foodexpress.core.dto.RestaurantDto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * F-05: Criteria API multi-criteria paginated search (cuisine, zone, rating, maxDeliveryTime, excluded allergens).
 */
@Stateless
public class RestaurantSearchService {

    @PersistenceContext(unitName = "foodexpressPU")
    private EntityManager em;

    public PageResponseDto<RestaurantDto> search(String cuisineName, String zoneCode,
                                                 BigDecimal minRating, Integer maxPrepMinutes,
                                                 List<String> excludedAllergens,
                                                 int page, int size) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Restaurant> cq = cb.createQuery(Restaurant.class);
        Root<Restaurant> root = cq.from(Restaurant.class);
        List<Predicate> predicates = buildPredicates(cb, cq, root, cuisineName, zoneCode,
                minRating, maxPrepMinutes, excludedAllergens);

        cq.where(predicates.toArray(Predicate[]::new)).orderBy(cb.desc(root.get("rating")), cb.asc(root.get("name")));
        TypedQuery<Restaurant> query = em.createQuery(cq);
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        query.setFirstResult(safePage * safeSize);
        query.setMaxResults(safeSize);

        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Restaurant> countRoot = countQuery.from(Restaurant.class);
        countQuery.select(cb.count(countRoot))
                .where(buildPredicates(cb, countQuery, countRoot, cuisineName, zoneCode,
                        minRating, maxPrepMinutes, excludedAllergens).toArray(Predicate[]::new));
        long total = em.createQuery(countQuery).getSingleResult();

        List<RestaurantDto> dtos = query.getResultList().stream().map(r -> new RestaurantDto(
                r.getId(),
                r.getName(),
                r.getZone().getCode(),
                r.getCuisine().getName(),
                r.getAddress().getCity(),
                r.getPlan().name(),
                r.getCapacityPerSlot(),
                r.getAvgPrepMinutes(),
                r.getRating(),
                r.isSuspended(),
                excludedAllergens != null ? excludedAllergens : List.of()
        )).toList();

        int totalPages = (int) Math.ceil((double) total / safeSize);
        return new PageResponseDto<>(dtos, safePage, safeSize, total, totalPages);
    }

    private List<Predicate> buildPredicates(CriteriaBuilder cb, CriteriaQuery<?> query, Root<Restaurant> root,
                                            String cuisineName, String zoneCode,
                                            BigDecimal minRating, Integer maxPrepMinutes,
                                            List<String> excludedAllergens) {
        List<Predicate> preds = new ArrayList<>();
        preds.add(cb.isFalse(root.get("suspended")));
        if (cuisineName != null && !cuisineName.isBlank()) {
            preds.add(cb.equal(cb.lower(root.get("cuisine").get("name")), cuisineName.trim().toLowerCase()));
        }
        if (zoneCode != null && !zoneCode.isBlank()) {
            preds.add(cb.equal(root.get("zone").get("code"), zoneCode.trim().toUpperCase()));
        }
        if (minRating != null) {
            preds.add(cb.greaterThanOrEqualTo(root.get("rating"), minRating));
        }
        if (maxPrepMinutes != null && maxPrepMinutes > 0) {
            preds.add(cb.lessThanOrEqualTo(root.get("avgPrepMinutes"), maxPrepMinutes));
        }
        if (excludedAllergens != null && !excludedAllergens.isEmpty()) {
            // Ensure restaurant has at least one dish WITHOUT the excluded allergens
            Subquery<Long> sub = query.subquery(Long.class);
            Root<Plat> plat = sub.from(Plat.class);
            Join<Plat, Allergen> alg = plat.join("allergens", JoinType.LEFT);
            sub.select(cb.literal(1L))
                    .where(
                            cb.equal(plat.get("restaurant"), root),
                            cb.or(alg.isNull(), cb.not(alg.get("code").in(excludedAllergens)))
                    );
            preds.add(cb.exists(sub));
        }
        return preds;
    }

    public List<java.util.Map<String, Object>> listArticles(Long restaurantId) {
        return em.createQuery(
                "SELECT a.id, a.name, a.price FROM Article a WHERE a.restaurant.id = :rid AND a.available = true ORDER BY a.id ASC",
                Object[].class)
                .setParameter("rid", restaurantId)
                .setMaxResults(12)
                .getResultList()
                .stream()
                .map(row -> java.util.Map.<String, Object>of(
                        "id", row[0],
                        "name", row[1],
                        "price", row[2]
                ))
                .toList();
    }
}
