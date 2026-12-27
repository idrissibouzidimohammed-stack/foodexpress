package ma.ensam.foodexpress.core.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "allergens")
@NamedQuery(name = "Allergen.findAll", query = "SELECT a FROM Allergen a ORDER BY a.code")
public class Allergen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 40, nullable = false, unique = true)
    private String code;

    @Column(length = 100, nullable = false)
    private String label;

    public Allergen() {
    }

    public Allergen(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
}
