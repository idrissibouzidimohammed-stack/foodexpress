package ma.ensam.foodexpress.core.domain;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * F-09 / RM-01 waitlist entry offered a freed slot for 10 minutes.
 */
@Entity
@Table(name = "slot_waitlist_entries")
public class SlotWaitlistEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "slot_id")
    private PreparationSlot slot;

    @Column(length = 120, nullable = false)
    private String clientEmail;

    @Column(length = 20, nullable = false)
    private String status = "WAITING"; // WAITING, OFFERED, ACCEPTED, EXPIRED

    @Column(nullable = false, updatable = false)
    private Instant joinedAt;

    private Instant offeredAt;
    private Instant offerExpiresAt;

    @PrePersist
    void onCreate() {
        if (this.joinedAt == null) this.joinedAt = Instant.now();
    }

    public Long getId() { return id; }
    public PreparationSlot getSlot() { return slot; }
    public void setSlot(PreparationSlot slot) { this.slot = slot; }
    public String getClientEmail() { return clientEmail; }
    public void setClientEmail(String clientEmail) { this.clientEmail = clientEmail; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getJoinedAt() { return joinedAt; }
    public Instant getOfferedAt() { return offeredAt; }
    public void setOfferedAt(Instant offeredAt) { this.offeredAt = offeredAt; }
    public Instant getOfferExpiresAt() { return offerExpiresAt; }
    public void setOfferExpiresAt(Instant offerExpiresAt) { this.offerExpiresAt = offerExpiresAt; }
}
