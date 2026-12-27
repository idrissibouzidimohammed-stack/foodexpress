package ma.ensam.foodexpress.core.domain;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * RM-08 / S-17: Append-only immutable audit log.
 * No setters exposed after construction, no UPDATE/DELETE operations allowed (even for ADMIN).
 */
@Entity
@Table(name = "audit_logs")
@NamedQuery(name = "AuditLog.findRecent", query = "SELECT a FROM AuditLog a ORDER BY a.occurredAt DESC")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 120, nullable = false, updatable = false)
    private String actorEmail;

    @Column(length = 40, nullable = false, updatable = false)
    private String actorRole;

    @Column(length = 80, nullable = false, updatable = false)
    private String action;

    @Column(length = 80, nullable = false, updatable = false)
    private String entityType;

    @Column(length = 80, updatable = false)
    private String entityId;

    @Column(length = 64, updatable = false)
    private String ipAddress;

    @Column(length = 1000, updatable = false)
    private String details;

    @Column(nullable = false, updatable = false)
    private Instant occurredAt;

    protected AuditLog() {
    }

    public AuditLog(String actorEmail, String actorRole, String action,
                    String entityType, String entityId, String ipAddress, String details) {
        this.actorEmail = actorEmail != null ? actorEmail : "anonymous";
        this.actorRole = actorRole != null ? actorRole : "UNKNOWN";
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.ipAddress = ipAddress != null ? ipAddress : "unknown";
        this.details = details;
        this.occurredAt = Instant.now();
    }

    @PrePersist
    void onCreate() {
        if (this.occurredAt == null) this.occurredAt = Instant.now();
    }

    @PreUpdate
    void preventUpdate() {
        throw new IllegalStateException("RM-08: Le journal d'audit est strictement en insertion seule (immutable)");
    }

    @PreRemove
    void preventRemove() {
        throw new IllegalStateException("RM-08: Suppression interdite dans le journal d'audit");
    }

    public Long getId() { return id; }
    public String getActorEmail() { return actorEmail; }
    public String getActorRole() { return actorRole; }
    public String getAction() { return action; }
    public String getEntityType() { return entityType; }
    public String getEntityId() { return entityId; }
    public String getIpAddress() { return ipAddress; }
    public String getDetails() { return details; }
    public Instant getOccurredAt() { return occurredAt; }
}
