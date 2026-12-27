package ma.ensam.foodexpress.core.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "user_accounts")
@NamedQueries({
        @NamedQuery(name = "UserAccount.findByEmail", query = "SELECT u FROM UserAccount u WHERE u.email = :email"),
        @NamedQuery(name = "UserAccount.findAll", query = "SELECT u FROM UserAccount u ORDER BY u.id")
})
public class UserAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 120, nullable = false, unique = true)
    private String keycloakSubject;

    @Column(length = 120, nullable = false, unique = true)
    private String email;

    @Column(length = 100, nullable = false)
    private String fullName;

    @Column(length = 30)
    private String phone;

    @Column(length = 30, nullable = false)
    private String role;

    @Embedded
    private Address defaultAddress;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "client_allergens",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "allergen_id"))
    private Set<Allergen> declaredAllergens = new HashSet<>();

    /** RM-06: if client abuses refusals, online/cash payment restriction until this date (30 days) */
    private Instant paymentRestrictedUntil;

    private boolean active = true;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (this.createdAt == null) this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getKeycloakSubject() { return keycloakSubject; }
    public void setKeycloakSubject(String keycloakSubject) { this.keycloakSubject = keycloakSubject; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Address getDefaultAddress() { return defaultAddress; }
    public void setDefaultAddress(Address defaultAddress) { this.defaultAddress = defaultAddress; }
    public Set<Allergen> getDeclaredAllergens() { return declaredAllergens; }
    public void setDeclaredAllergens(Set<Allergen> declaredAllergens) { this.declaredAllergens = declaredAllergens; }
    public Instant getPaymentRestrictedUntil() { return paymentRestrictedUntil; }
    public void setPaymentRestrictedUntil(Instant paymentRestrictedUntil) { this.paymentRestrictedUntil = paymentRestrictedUntil; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
}
