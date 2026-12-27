package ma.ensam.foodexpress.core.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Preparation time slot with capacity control and optimistic lock (F-08, RM-01).
 */
@Entity
@Table(name = "preparation_slots")
public class PreparationSlot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    @Column(nullable = false)
    private Instant slotStart;

    @Column(nullable = false)
    private Instant slotEnd;

    private int maxCapacity;
    private int reservedCount;

    @OneToMany(mappedBy = "slot", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("joinedAt ASC")
    private List<SlotWaitlistEntry> waitlist = new ArrayList<>();

    public boolean hasCapacity() {
        return reservedCount < maxCapacity;
    }

    public Long getId() { return id; }
    public Long getVersion() { return version; }
    public Restaurant getRestaurant() { return restaurant; }
    public void setRestaurant(Restaurant restaurant) { this.restaurant = restaurant; }
    public Instant getSlotStart() { return slotStart; }
    public void setSlotStart(Instant slotStart) { this.slotStart = slotStart; }
    public Instant getSlotEnd() { return slotEnd; }
    public void setSlotEnd(Instant slotEnd) { this.slotEnd = slotEnd; }
    public int getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }
    public int getReservedCount() { return reservedCount; }
    public void setReservedCount(int reservedCount) { this.reservedCount = reservedCount; }
    public List<SlotWaitlistEntry> getWaitlist() { return waitlist; }
}
