package ma.ensam.foodexpress.core.rules;

import jakarta.persistence.Version;
import ma.ensam.foodexpress.core.domain.Article;
import ma.ensam.foodexpress.core.domain.Plat;
import ma.ensam.foodexpress.core.domain.PreparationSlot;
import ma.ensam.foodexpress.core.domain.PromoCode;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * RM-07: Optimistic locking (@Version) and last-portion stock enforcement.
 */
class RM07Test {

    @Test
    void entitiesCarryOptimisticLockVersionAnnotation() throws NoSuchFieldException {
        Field articleVersion = Article.class.getDeclaredField("version");
        Field slotVersion = PreparationSlot.class.getDeclaredField("version");
        Field promoVersion = PromoCode.class.getDeclaredField("version");
        assertNotNull(articleVersion.getAnnotation(Version.class));
        assertNotNull(slotVersion.getAnnotation(Version.class));
        assertNotNull(promoVersion.getAnnotation(Version.class));
    }

    @Test
    void lastPortionDishBlocksSecondConcurrentRequest() {
        Plat plat = new Plat();
        plat.setName("Couscous Royal");
        plat.setAvailable(true);
        plat.setRemainingStock(1);

        assertTrue(plat.isInStock(1));
        assertFalse(plat.isInStock(2));
        plat.setRemainingStock(0);
        assertFalse(plat.isInStock(1));
    }
}
