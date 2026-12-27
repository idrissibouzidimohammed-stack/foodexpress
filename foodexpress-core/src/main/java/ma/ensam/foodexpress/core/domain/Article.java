package ma.ensam.foodexpress.core.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Base class demonstrating @Inheritance(JOINED) requirement (Section 7):
 * Article -> Plat, Menu, Boisson.
 */
@Entity
@Table(name = "articles")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Article {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    @Column(length = 120, nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal price;

    private boolean available = true;

    @Column(length = 255)
    private String imagePath;

    public Long getId() { return id; }
    public Long getVersion() { return version; }
    public Restaurant getRestaurant() { return restaurant; }
    public void setRestaurant(Restaurant restaurant) { this.restaurant = restaurant; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
