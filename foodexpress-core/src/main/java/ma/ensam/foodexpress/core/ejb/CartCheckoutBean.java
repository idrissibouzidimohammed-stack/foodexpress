package ma.ensam.foodexpress.core.ejb;

import jakarta.ejb.Stateful;
import ma.ensam.foodexpress.contracts.enums.PaymentMethod;
import ma.ensam.foodexpress.core.dto.CreateOrderRequestDto;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * F-07: @Stateful EJB managing the multi-step checkout wizard:
 * cart -> address -> slot -> payment method -> summary -> confirmation.
 */
@Stateful
public class CartCheckoutBean implements Serializable {
    private Long restaurantId;
    private Long slotId;
    private final List<CreateOrderRequestDto.OrderLineDto> lines = new ArrayList<>();
    private String street;
    private String city;
    private PaymentMethod paymentMethod = PaymentMethod.CARTE;
    private String promoCode;
    private Instant scheduledFor;

    public void selectRestaurant(Long restaurantId) {
        if (this.restaurantId != null && !this.restaurantId.equals(restaurantId)) {
            this.lines.clear();
        }
        this.restaurantId = restaurantId;
    }

    public void addLine(Long articleId, int quantity, String note) {
        if (quantity <= 0) throw new IllegalArgumentException("La quantite doit etre positive");
        this.lines.add(new CreateOrderRequestDto.OrderLineDto(articleId, quantity, note));
    }

    public void setDeliveryAddress(String street, String city) {
        this.street = street;
        this.city = city;
    }

    public void selectSlot(Long slotId, Instant scheduledFor) {
        this.slotId = slotId;
        this.scheduledFor = scheduledFor;
    }

    public void selectPayment(PaymentMethod method, String promoCode) {
        this.paymentMethod = method;
        this.promoCode = promoCode;
    }

    public CreateOrderRequestDto buildRequest() {
        if (restaurantId == null || lines.isEmpty()) {
            throw new IllegalStateException("Panier vide ou restaurant non selectionne");
        }
        return new CreateOrderRequestDto(restaurantId, slotId, List.copyOf(lines),
                paymentMethod, street, city, promoCode, scheduledFor);
    }

    public void reset() {
        this.restaurantId = null;
        this.slotId = null;
        this.lines.clear();
        this.street = null;
        this.city = null;
        this.promoCode = null;
        this.scheduledFor = null;
    }
}
