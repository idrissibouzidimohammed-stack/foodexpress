package ma.ensam.foodexpress.courier.domain;

import jakarta.persistence.*;
import ma.ensam.foodexpress.contracts.enums.DeliveryStatus;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "deliveries")
public class Delivery {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false, unique = true)
    private Long orderId;

    private Long courierId;

    @Column(nullable = false)
    private String zoneCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status = DeliveryStatus.EN_ATTENTE_AFFECTATION;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal feeAmount = new BigDecimal("15.00");

    @Column(precision = 4, scale = 2, nullable = false)
    private BigDecimal surgeMultiplier = BigDecimal.ONE;

    private Instant assignedAt;
    private Instant promisedAt;

    public Long getId() { return id; }
    public Long getVersion() { return version; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getCourierId() { return courierId; }
    public void setCourierId(Long courierId) { this.courierId = courierId; }
    public String getZoneCode() { return zoneCode; }
    public void setZoneCode(String zoneCode) { this.zoneCode = zoneCode; }
    public DeliveryStatus getStatus() { return status; }
    public void setStatus(DeliveryStatus status) { this.status = status; }
    public BigDecimal getFeeAmount() { return feeAmount; }
    public void setFeeAmount(BigDecimal feeAmount) { this.feeAmount = feeAmount; }
    public BigDecimal getSurgeMultiplier() { return surgeMultiplier; }
    public void setSurgeMultiplier(BigDecimal surgeMultiplier) { this.surgeMultiplier = surgeMultiplier; }
    public Instant getAssignedAt() { return assignedAt; }
    public void setAssignedAt(Instant assignedAt) { this.assignedAt = assignedAt; }
    public Instant getPromisedAt() { return promisedAt; }
    public void setPromisedAt(Instant promisedAt) { this.promisedAt = promisedAt; }
}
