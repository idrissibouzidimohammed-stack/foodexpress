package ma.ensam.foodexpress.core.rest;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ma.ensam.foodexpress.contracts.constants.Roles;
import ma.ensam.foodexpress.core.ejb.AuditServiceBean;
import ma.ensam.foodexpress.core.ejb.DashboardAndAdminServiceBean;

import java.time.LocalDate;
import java.util.Map;

@Path("/admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DashboardAndAdminResource {

    @Inject
    private DashboardAndAdminServiceBean dashboardService;

    @Inject
    private AuditServiceBean auditService;

    @GET
    @Path("/kpis")
    @RolesAllowed({Roles.ADMIN, Roles.COMPTABLE, Roles.DISPATCHER, Roles.SUPPORT})
    public Map<String, Object> kpis() {
        return dashboardService.computeKpis();
    }

    @GET
    @Path("/audit")
    @RolesAllowed({Roles.ADMIN})
    public Response auditLogs(@QueryParam("limit") @DefaultValue("100") int limit) {
        return Response.ok(auditService.findRecent(limit)).build();
    }

    @POST
    @Path("/restaurants/{id}/delegate")
    @RolesAllowed({Roles.RESTAURATEUR, Roles.ADMIN})
    public Response delegate(@PathParam("id") Long restaurantId,
                             @QueryParam("ownerEmail") String ownerEmail,
                             @QueryParam("delegateEmail") String delegateEmail,
                             @QueryParam("days") @DefaultValue("7") int days) {
        LocalDate start = LocalDate.now();
        var d = dashboardService.delegateRestaurant(restaurantId, ownerEmail, delegateEmail,
                start, start.plusDays(Math.max(0, days - 1)));
        return Response.status(Response.Status.CREATED)
                .entity(Map.of("delegationId", d.getId(), "validUntil", d.getEndDate().toString()))
                .build();
    }
}
