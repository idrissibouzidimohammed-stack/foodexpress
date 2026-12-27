package ma.ensam.foodexpress.core.ejb;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensam.foodexpress.core.domain.AuditLog;

import java.util.List;

/**
 * RM-08 / S-17: Append-only audit service using REQUIRES_NEW so audit entries survive rollbacks.
 */
@Stateless
public class AuditServiceBean {

    @PersistenceContext(unitName = "foodexpressPU")
    private EntityManager em;

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void record(String actorEmail, String actorRole, String action,
                       String entityType, String entityId, String ipAddress, String details) {
        AuditLog entry = new AuditLog(actorEmail, actorRole, action, entityType, entityId, ipAddress, details);
        em.persist(entry);
    }

    public List<AuditLog> findRecent(int maxResults) {
        return em.createNamedQuery("AuditLog.findRecent", AuditLog.class)
                .setMaxResults(Math.min(maxResults, 500))
                .getResultList();
    }
}
