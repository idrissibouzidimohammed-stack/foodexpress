package ma.ensam.foodexpress.core.ejb;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensam.foodexpress.core.domain.PreparationSlot;
import ma.ensam.foodexpress.core.domain.SlotWaitlistEntry;

/**
 * F-09: Persists waitlist entries in an independent transaction (REQUIRES_NEW)
 * so they are not rolled back when OrderServiceBean rejects the full-slot order.
 */
@Stateless
public class WaitlistServiceBean {

    @PersistenceContext(unitName = "foodexpressPU")
    private EntityManager em;

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public SlotWaitlistEntry addToWaitlist(Long slotId, String clientEmail) {
        PreparationSlot managedSlot = em.find(PreparationSlot.class, slotId);
        if (managedSlot == null) {
            throw new IllegalArgumentException("Creneau introuvable: " + slotId);
        }
        SlotWaitlistEntry entry = new SlotWaitlistEntry();
        entry.setSlot(managedSlot);
        entry.setClientEmail(clientEmail);
        em.persist(entry);
        return entry;
    }
}
