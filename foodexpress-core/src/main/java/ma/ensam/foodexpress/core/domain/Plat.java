package ma.ensam.foodexpress.core.domain;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Dish entity with daily stock tracking and optimistic lock inherited from Article (RM-02, RM-07).
 */
@Entity
@Table(name = "plats")
public class Plat extends Article {
    private boolean dailySpecial = false;

    /** Null means unlimited stock; integer >= 0 enforces limited quantity (F-02, RM-07). */
    private Integer remainingStock;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "plat_allergens",
            joinColumns = @JoinColumn(name = "plat_id"),
            inverseJoinColumns = @JoinColumn(name = "allergen_id"))
    private Set<Allergen> allergens = new HashSet<>();

    public boolean isInStock(int qty) {
        if (!isAvailable()) return false;
        return remainingStock == null || remainingStock >= qty;
    }

    public boolean isDailySpecial() { return dailySpecial; }
    public void setDailySpecial(boolean dailySpecial) { this.dailySpecial = dailySpecial; }
    public Integer getRemainingStock() { return remainingStock; }
    public void setRemainingStock(Integer remainingStock) { this.remainingStock = remainingStock; }
    public Set<Allergen> getAllergens() { return allergens; }
    public void setAllergens(Set<Allergen> allergens) { this.allergens = allergens; }
}
