package ma.ensam.foodexpress.contracts.constants;

/**
 * RBAC Role constants matching Cahier des charges Section 4 + S-04 service role.
 */
public final class Roles {
    public static final String ADMIN = "ADMIN";
    public static final String RESTAURATEUR = "RESTAURATEUR";
    public static final String LIVREUR = "LIVREUR";
    public static final String DISPATCHER = "DISPATCHER";
    public static final String SUPPORT = "SUPPORT";
    public static final String COMPTABLE = "COMPTABLE";
    public static final String CLIENT = "CLIENT";
    public static final String SERVICE_INTERNAL = "SERVICE_INTERNAL";

    private Roles() {
    }
}
