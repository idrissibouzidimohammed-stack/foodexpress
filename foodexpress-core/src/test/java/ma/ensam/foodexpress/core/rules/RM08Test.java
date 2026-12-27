package ma.ensam.foodexpress.core.rules;

import ma.ensam.foodexpress.contracts.constants.Roles;
import ma.ensam.foodexpress.core.domain.AuditLog;
import ma.ensam.foodexpress.core.security.AccessPolicy;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

/**
 * RM-08 & S-08: Append-only immutable audit log and strict RBAC field masking.
 */
class RM08Test {

    @Test
    void auditLogRejectsUpdateAndDeleteEvenByAdmin() throws Exception {
        AuditLog log = new AuditLog("admin@foodexpress.local", Roles.ADMIN,
                "READ_ADDRESS", "UserAccount", "42", "10.0.0.1", "test");
        Method preUpdate = AuditLog.class.getDeclaredMethod("preventUpdate");
        preUpdate.setAccessible(true);
        Method preRemove = AuditLog.class.getDeclaredMethod("preventRemove");
        preRemove.setAccessible(true);

        assertThrows(Exception.class, () -> preUpdate.invoke(log));
        assertThrows(Exception.class, () -> preRemove.invoke(log));
    }

    @Test
    void rbacPreventsAdminModifyingPaidOrderAndMasksFieldsForComptable() {
        assertFalse(AccessPolicy.canModifyPaidOrder(Roles.ADMIN));
        assertFalse(AccessPolicy.canViewClientContactInfo(Roles.COMPTABLE));
        assertFalse(AccessPolicy.canViewPaymentDetails(Roles.SUPPORT));
        assertFalse(AccessPolicy.canViewPaymentDetails(Roles.LIVREUR));
    }
}
