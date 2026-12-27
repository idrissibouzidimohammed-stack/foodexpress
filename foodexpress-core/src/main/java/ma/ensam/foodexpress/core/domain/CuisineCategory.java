package ma.ensam.foodexpress.core.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "cuisine_categories")
@NamedQuery(name = "CuisineCategory.findAll", query = "SELECT c FROM CuisineCategory c ORDER BY c.name")
public class CuisineCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 60, nullable = false, unique = true)
    private String name;

    public CuisineCategory() {
    }

    public CuisineCategory(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
