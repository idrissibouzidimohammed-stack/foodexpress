package ma.ensam.foodexpress.core.rest;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ma.ensam.foodexpress.contracts.constants.Roles;
import ma.ensam.foodexpress.contracts.enums.OrderStatus;
import ma.ensam.foodexpress.core.dto.CreateOrderRequestDto;
import ma.ensam.foodexpress.core.dto.ForceSubstitutionRequestDto;
import ma.ensam.foodexpress.core.dto.OrderSummaryDto;
import ma.ensam.foodexpress.core.ejb.OrderServiceBean;
import ma.ensam.foodexpress.core.ejb.PreparationServiceBean;
import ma.ensam.foodexpress.core.security.RequestContextHolder;

@Path("/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderResource {

    @Inject
    private OrderServiceBean orderService;

    @Inject
    private PreparationServiceBean preparationService;

    @POST
    @RolesAllowed({Roles.CLIENT, Roles.ADMIN})
    public Response create(@Valid CreateOrderRequestDto request) {
        var ctx = RequestContextHolder.get()
                .orElse(new RequestContextHolder.RequestContext("client@foodexpress.local", Roles.CLIENT, "127.0.0.1", "n/a"));
        OrderSummaryDto dto = orderService.placeOrder(request, ctx.email(), ctx.role());
        return Response.status(Response.Status.CREATED).entity(dto).build();
    }

    @POST
    @Path("/{orderId}/force-substitution")
    @RolesAllowed({Roles.RESTAURATEUR, Roles.ADMIN})
    public OrderSummaryDto forceSubstitution(@PathParam("orderId") Long orderId,
                                             @Valid ForceSubstitutionRequestDto request) {
        var ctx = RequestContextHolder.get()
                .orElse(new RequestContextHolder.RequestContext("resto@foodexpress.local", Roles.RESTAURATEUR, "127.0.0.1", "n/a"));
        return orderService.forceSubstitution(
                new ForceSubstitutionRequestDto(orderId, request.replacementDescription(), request.justification()),
                ctx.role());
    }

    @POST
    @Path("/{orderId}/accept-substitution")
    @RolesAllowed({Roles.CLIENT})
    public OrderSummaryDto acceptSubstitution(@PathParam("orderId") Long orderId) {
        var ctx = RequestContextHolder.get()
                .orElse(new RequestContextHolder.RequestContext("client@foodexpress.local", Roles.CLIENT, "127.0.0.1", "n/a"));
        return orderService.acceptSubstitution(orderId, ctx.email(), ctx.role());
    }

    @PATCH
    @Path("/{orderId}/status")
    @RolesAllowed({Roles.RESTAURATEUR, Roles.LIVREUR, Roles.DISPATCHER, Roles.ADMIN})
    public Response transitionStatus(@PathParam("orderId") Long orderId,
                                     @QueryParam("status") OrderStatus status,
                                     @QueryParam("prepMinutes") Integer prepMinutes) {
        preparationService.transition(orderId, status, prepMinutes);
        return Response.ok(java.util.Map.of("orderId", orderId, "status", status)).build();
    }
}
