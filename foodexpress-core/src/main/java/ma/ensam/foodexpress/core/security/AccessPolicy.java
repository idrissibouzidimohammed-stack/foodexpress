package ma.ensam.foodexpress.core.security;

import ma.ensam.foodexpress.contracts.constants.Roles;
import ma.ensam.foodexpress.core.domain.Restaurant;
import ma.ensam.foodexpress.core.domain.RestaurantDelegation;

import java.time.LocalDate;
import java.util.List;

/**
 * S-06 / S-07 / F-35: Centralized server-side RBAC and resource ownership checks.
 */
public final class AccessPolicy {

    private AccessPolicy() {}

    public static boolean canManageRestaurant(String actorEmail, String actorRole,
                                              Restaurant restaurant,
                                              List<RestaurantDelegation> activeDelegations,
                                              LocalDate today) {
        if (Roles.ADMIN.equals(actorRole)) return true;
        if (!Roles.RESTAURATEUR.equals(actorRole)) return false;
        if (restaurant.getOwnerEmail().equalsIgnoreCase(actorEmail)) return true;
        return activeDelegations.stream().anyMatch(d ->
                d.isActive()
                        && d.getRestaurant().getId().equals(restaurant.getId())
                        && d.getDelegateEmail().equalsIgnoreCase(actorEmail)
                        && !today.isBefore(d.getStartDate())
                        && !today.isAfter(d.getEndDate()));
    }

    public static boolean canModifyPaidOrder(String actorRole) {
        // Section 4: even ADMIN cannot modify a paid order!
        return false;
    }

    public static boolean canViewClientContactInfo(String actorRole) {
        // Section 4 & S-08: COMPTABLE never receives client address or phone
        return !Roles.COMPTABLE.equals(actorRole) && !Roles.LIVREUR.equals(actorRole);
    }

    public static boolean canViewPaymentDetails(String actorRole) {
        // Section 4: LIVREUR and SUPPORT cannot view payment data
        return !Roles.LIVREUR.equals(actorRole) && !Roles.SUPPORT.equals(actorRole);
    }
}
