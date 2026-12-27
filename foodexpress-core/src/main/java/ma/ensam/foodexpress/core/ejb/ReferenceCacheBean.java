package ma.ensam.foodexpress.core.ejb;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.ConcurrencyManagement;
import jakarta.ejb.ConcurrencyManagementType;
import jakarta.ejb.Lock;
import jakarta.ejb.LockType;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensam.foodexpress.core.domain.Allergen;
import ma.ensam.foodexpress.core.domain.CuisineCategory;
import ma.ensam.foodexpress.core.domain.DeliveryZone;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Singleton @Startup caching reference tables (zones, cuisines, allergens) and dashboard KPIs.
 */
@Singleton
@Startup
@ConcurrencyManagement(ConcurrencyManagementType.CONTAINER)
public class ReferenceCacheBean {

    @PersistenceContext(unitName = "foodexpressPU")
    private EntityManager em;

    private List<DeliveryZone> zones = Collections.emptyList();
    private List<CuisineCategory> cuisines = Collections.emptyList();
    private List<Allergen> allergens = Collections.emptyList();
    private final Map<String, Object> kpiSnapshot = new ConcurrentHashMap<>();

    @PostConstruct
    public void refresh() {
        this.zones = em.createNamedQuery("DeliveryZone.findAll", DeliveryZone.class).getResultList();
        this.cuisines = em.createNamedQuery("CuisineCategory.findAll", CuisineCategory.class).getResultList();
        this.allergens = em.createNamedQuery("Allergen.findAll", Allergen.class).getResultList();
    }

    @Lock(LockType.READ)
    public List<DeliveryZone> getZones() { return zones; }

    @Lock(LockType.READ)
    public List<CuisineCategory> getCuisines() { return cuisines; }

    @Lock(LockType.READ)
    public List<Allergen> getAllergens() { return allergens; }

    @Lock(LockType.WRITE)
    public void updateKpi(String key, Object value) { kpiSnapshot.put(key, value); }

    @Lock(LockType.READ)
    public Map<String, Object> getKpiSnapshot() { return Collections.unmodifiableMap(kpiSnapshot); }
}
