package ma.ensam.foodexpress.core.rules;

import ma.ensam.foodexpress.core.domain.PromoCode;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * RM-06: Single-use promo code cannot be redeemed twice or below minimum order subtotal.
 */
class RM06Test {

    @Test
    void singleUsePromoCodeCannotBeUsedTwice() {
        PromoCode promo = new PromoCode();
        promo.setCode("WELCOME20");
        promo.setDiscountAmount(new BigDecimal("20.00"));
        promo.setMinimumOrderAmount(new BigDecimal("60.00"));
        promo.setMaxUses(1);
        promo.setUsedCount(0);
        promo.setExpiresAt(Instant.now().plus(1, ChronoUnit.DAYS));

        Instant now = Instant.now();
        assertFalse(promo.isRedeemable(new BigDecimal("40.00"), now));
        assertTrue(promo.isRedeemable(new BigDecimal("80.00"), now));

        promo.setUsedCount(1);
        assertFalse(promo.isRedeemable(new BigDecimal("80.00"), now));
    }
}
