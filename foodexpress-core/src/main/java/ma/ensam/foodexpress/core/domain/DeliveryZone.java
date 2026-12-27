package ma.ensam.foodexpress.core.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "delivery_zones")
@NamedQuery(name = "DeliveryZone.findAll", query = "SELECT z FROM DeliveryZone z ORDER BY z.code")
public class DeliveryZone {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 30, nullable = false, unique = true)
    private String code;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(precision = 8, scale = 2, nullable = false)
    private BigDecimal baseFee;

    @Column(nullable = false)
    private boolean surgeActive = false;

    public DeliveryZone() {
    }

    public DeliveryZone(String code, String name, BigDecimal baseFee) {
        this.code = code;
        this.name = name;
        this.baseFee = baseFee;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getBaseFee() { return baseFee; }
    public void setBaseFee(BigDecimal baseFee) { this.baseFee = baseFee; }
    public boolean isSurgeActive() { return surgeActive; }
    public void setSurgeActive(boolean surgeActive) { this.surgeActive = surgeActive; }
}
