package ma.ensam.foodexpress.core.rest;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ma.ensam.foodexpress.contracts.dto.PageResponseDto;
import ma.ensam.foodexpress.core.dto.RestaurantDto;
import ma.ensam.foodexpress.core.ejb.ReferenceCacheBean;
import ma.ensam.foodexpress.core.ejb.RestaurantSearchService;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Path("/restaurants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RestaurantResource {

    @Inject
    private RestaurantSearchService searchService;

    @Inject
    private ReferenceCacheBean cache;

    @GET
    public PageResponseDto<RestaurantDto> search(
            @QueryParam("cuisine") String cuisine,
            @QueryParam("zone") String zone,
            @QueryParam("minRating") BigDecimal minRating,
            @QueryParam("maxPrepMinutes") Integer maxPrepMinutes,
            @QueryParam("excludeAllergens") String excludeAllergens,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        List<String> excluded = (excludeAllergens == null || excludeAllergens.isBlank())
                ? List.of()
                : Arrays.stream(excludeAllergens.split(",")).map(String::trim).map(String::toUpperCase).toList();
        return searchService.search(cuisine, zone, minRating, maxPrepMinutes, excluded, page, size);
    }

    @GET
    @Path("/{id}/articles")
    public Response articles(@PathParam("id") Long id) {
        return Response.ok(searchService.listArticles(id)).build();
    }

    @GET
    @Path("/references")
    public Response references() {
        return Response.ok(java.util.Map.of(
                "zones", cache.getZones().stream().map(z -> z.getCode() + ":" + z.getName()).toList(),
                "cuisines", cache.getCuisines().stream().map(c -> c.getName()).toList(),
                "allergens", cache.getAllergens().stream().map(a -> a.getCode()).toList()
        )).build();
    }
}
