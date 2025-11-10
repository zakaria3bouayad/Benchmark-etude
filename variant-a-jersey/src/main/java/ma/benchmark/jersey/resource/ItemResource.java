package ma.benchmark.jersey.resource;

import com.example.common.dto.ItemDto;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import ma.benchmark.jersey.service.ItemService;

import java.net.URI;
import java.util.List;

/**
 * Ressource REST pour la gestion des Items.
 */
@Path("/items")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ItemResource {

    private final ItemService itemService = new ItemService();

    @GET
    public Response list(
        @QueryParam("categoryId") Integer categoryId,
        @DefaultValue("0") @QueryParam("page") int page,
        @DefaultValue("20") @QueryParam("size") int size
    ) {
        int normalizedPage = Math.max(page, 0);
        int normalizedSize = Math.min(Math.max(size, 1), 200);
        List<ItemDto> items = itemService.findAll(categoryId, normalizedPage, normalizedSize);
        return Response.ok(items).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        ItemDto item = itemService.findById(id);
        return Response.ok(item).build();
    }

    @POST
    public Response create(@Valid ItemDto dto) {
        ItemDto created = itemService.create(dto);
        return Response
            .created(URI.create("/api/items/" + created.getId()))
            .entity(created)
            .build();
    }

    @PUT
    @Path("/{id}")
    public Response update(
        @PathParam("id") Long id,
        @Valid ItemDto dto
    ) {
        ItemDto updated = itemService.update(id, dto);
        return Response.ok(updated).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        itemService.delete(id);
        return Response.noContent().build();
    }
}

