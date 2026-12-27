package ma.ensam.foodexpress.core.domain;

import jakarta.persistence.*;
import ma.ensam.foodexpress.contracts.enums.OrderStatus;
import ma.ensam.foodexpress.contracts.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@NamedQueries({
        @NamedQuery(name = "Order.findByClient", query = "SELECT o FROM Order o WHERE o.clientEmail = :email ORDER BY o.createdAt DESC"),
        @NamedQuery(name = "Order.findExpiredUnpaid",
                query = "SELECT o FROM Order o WHERE o.status = :status AND o.paymentDeadline < :now"),
        @NamedQuery(name = "Order.countActiveByClient",
                query = "SELECT COUNT(o) FROM Order o WHERE o.clientEmail = :email AND o.status IN :activeStatuses"),
        @NamedQuery(name = "Order.findScheduledDueForReminder",
                query = "SELECT o FROM Order o WHERE o.scheduledFor IS NOT NULL AND o.reminderSent = false AND o.scheduledFor BETWEEN :now AND :threshold")
})
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(length = 40, nullable = false, unique = true)
    private String orderNumber;

    @Column(length = 120, nullable = false)
    private String clientEmail;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "slot_id")
    private PreparationSlot preparationSlot;

    @Embedded
    private Address deliveryAddress;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private OrderStatus status = OrderStatus.BROUILLON;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private PaymentMethod paymentMethod = PaymentMethod.CARTE;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal deliveryFee = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(length = 40)
    private String promoCodeApplied;

    private boolean paid = false;
    private Instant paymentDeadline;
    private Instant scheduledFor;
    private boolean reminderSent = false;
    private Instant promisedAt;
    private Instant deliveredAt;
    private Integer estimatedPrepMinutes;
    private Long assignedCourierId;

    /** RM-02 substitution fields */
    @Column(length = 500)
    private String allergenBlockReason;
    @Column(length = 500)
    private String substitutionJustification;
    private boolean substitutionAcceptedByClient = false;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private OrderInvoice invoice;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (this.createdAt == null) this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getVersion() { return version; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public String getClientEmail() { return clientEmail; }
    public void setClientEmail(String clientEmail) { this.clientEmail = clientEmail; }
    public Restaurant getRestaurant() { return restaurant; }
    public void setRestaurant(Restaurant restaurant) { this.restaurant = restaurant; }
    public PreparationSlot getPreparationSlot() { return preparationSlot; }
    public void setPreparationSlot(PreparationSlot preparationSlot) { this.preparationSlot = preparationSlot; }
    public Address getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(Address deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public OrderStatus getStatus() { return status; }
public void setStatus(OrderStatus status) {
    this.status = status;
    if (status == OrderStatus.LIVREE && deliveredAt == null) {
        deliveredAt = Instant.now();
    }
}
public Instant getDeliveredAt() { return deliveredAt; }    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(BigDecimal deliveryFee) { this.deliveryFee = deliveryFee; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getPromoCodeApplied() { return promoCodeApplied; }
    public void setPromoCodeApplied(String promoCodeApplied) { this.promoCodeApplied = promoCodeApplied; }
    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }
    public Instant getPaymentDeadline() { return paymentDeadline; }
    public void setPaymentDeadline(Instant paymentDeadline) { this.paymentDeadline = paymentDeadline; }
    public Instant getScheduledFor() { return scheduledFor; }
    public void setScheduledFor(Instant scheduledFor) { this.scheduledFor = scheduledFor; }
    public boolean isReminderSent() { return reminderSent; }
    public void setReminderSent(boolean reminderSent) { this.reminderSent = reminderSent; }
    public Instant getPromisedAt() { return promisedAt; }
    public void setPromisedAt(Instant promisedAt) { this.promisedAt = promisedAt; }
    public Integer getEstimatedPrepMinutes() { return estimatedPrepMinutes; }
    public void setEstimatedPrepMinutes(Integer estimatedPrepMinutes) { this.estimatedPrepMinutes = estimatedPrepMinutes; }
    public Long getAssignedCourierId() { return assignedCourierId; }
    public void setAssignedCourierId(Long assignedCourierId) { this.assignedCourierId = assignedCourierId; }
    public String getAllergenBlockReason() { return allergenBlockReason; }
    public void setAllergenBlockReason(String allergenBlockReason) { this.allergenBlockReason = allergenBlockReason; }
    public String getSubstitutionJustification() { return substitutionJustification; }
    public void setSubstitutionJustification(String substitutionJustification) { this.substitutionJustification = substitutionJustification; }
    public boolean isSubstitutionAcceptedByClient() { return substitutionAcceptedByClient; }
    public void setSubstitutionAcceptedByClient(boolean substitutionAcceptedByClient) { this.substitutionAcceptedByClient = substitutionAcceptedByClient; }
    public List<OrderItem> getItems() { return items; }
    public OrderInvoice getInvoice() { return invoice; }
    public void setInvoice(OrderInvoice invoice) { this.invoice = invoice; }
    public Instant getCreatedAt() { return createdAt; }
}
