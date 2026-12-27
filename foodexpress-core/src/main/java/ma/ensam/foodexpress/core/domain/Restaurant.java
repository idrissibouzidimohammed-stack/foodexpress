package ma.ensam.foodexpress.core.domain;

import jakarta.persistence.*;
import ma.ensam.foodexpress.contracts.enums.RestaurantPlan;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "restaurants")
@NamedQueries({
        @NamedQuery(name = "Restaurant.findActive", query = "SELECT r FROM Restaurant r WHERE r.suspended = false ORDER BY r.name"),
        @NamedQuery(name = "Restaurant.findByOwner", query = "SELECT r FROM Restaurant r WHERE r.ownerEmail = :email")
})
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(length = 120, nullable = false)
    private String name;

    @Column(length = 120, nullable = false)
    private String ownerEmail;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "zone_id", nullable = false)
    private DeliveryZone zone;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cuisine_id", nullable = false)
    private CuisineCategory cuisine;

    @Embedded
    private Address address;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private RestaurantPlan plan = RestaurantPlan.ESSENTIEL;

    @Column(length = 120)
    private String openingHours;

    private int capacityPerSlot = 10;
    private int avgPrepMinutes = 25;

    @Column(precision = 3, scale = 2)
    private BigDecimal rating = new BigDecimal("4.50");

    private boolean suspended = false;

    @Column(length = 300)
    private String suspensionReason;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Article> articles = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (this.createdAt == null) this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getVersion() { return version; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }
    public DeliveryZone getZone() { return zone; }
    public void setZone(DeliveryZone zone) { this.zone = zone; }
    public CuisineCategory getCuisine() { return cuisine; }
    public void setCuisine(CuisineCategory cuisine) { this.cuisine = cuisine; }
    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }
    public RestaurantPlan getPlan() { return plan; }
    public void setPlan(RestaurantPlan plan) { this.plan = plan; }
    public String getOpeningHours() { return openingHours; }
    public void setOpeningHours(String openingHours) { this.openingHours = openingHours; }
    public int getCapacityPerSlot() { return capacityPerSlot; }
    public void setCapacityPerSlot(int capacityPerSlot) { this.capacityPerSlot = capacityPerSlot; }
    public int getAvgPrepMinutes() { return avgPrepMinutes; }
    public void setAvgPrepMinutes(int avgPrepMinutes) { this.avgPrepMinutes = avgPrepMinutes; }
    public BigDecimal getRating() { return rating; }
    public void setRating(BigDecimal rating) { this.rating = rating; }
    public boolean isSuspended() { return suspended; }
    public void setSuspended(boolean suspended) { this.suspended = suspended; }
    public String getSuspensionReason() { return suspensionReason; }
    public void setSuspensionReason(String suspensionReason) { this.suspensionReason = suspensionReason; }
    public List<Article> getArticles() { return articles; }
    public Instant getCreatedAt() { return createdAt; }
}
