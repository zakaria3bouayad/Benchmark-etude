package ma.benchmark.jersey.resource;

import com.example.common.dto.CategoryDto;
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

import ma.benchmark.jersey.service.CategoryService;

import java.net.URI;
import java.util.List;

/**
 * Ressource REST pour la gestion des catégories.
 */
@Path("/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoryResource {

    private final CategoryService categoryService = new CategoryService();

    @GET
    public Response list(
        @DefaultValue("0") @QueryParam("page") int page,
        @DefaultValue("20") @QueryParam("size") int size
    ) {
        int normalizedPage = Math.max(page, 0);
        int normalizedSize = Math.min(Math.max(size, 1), 200);
        List<CategoryDto> categories = categoryService.findAll(normalizedPage, normalizedSize);
        return Response.ok(categories).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(
        @PathParam("id") Long id,
        @DefaultValue("false") @QueryParam("withItems") boolean withItems
    ) {
        CategoryDto category = categoryService.findById(id, withItems);
        return Response.ok(category).build();
    }

    @GET
    @Path("/{id}/items")
    public Response listItems(
        @PathParam("id") Long id,
        @DefaultValue("0") @QueryParam("page") int page,
        @DefaultValue("20") @QueryParam("size") int size
    ) {
        int normalizedPage = Math.max(page, 0);
        int normalizedSize = Math.min(Math.max(size, 1), 200);
        List<ItemDto> items = categoryService.findItems(id, normalizedPage, normalizedSize);
        return Response.ok(items).build();
    }

    @POST
    public Response create(@Valid CategoryDto dto) {
        CategoryDto created = categoryService.create(dto);
        return Response
            .created(URI.create("/api/categories/" + created.getId()))
            .entity(created)
            .build();
    }

    @PUT
    @Path("/{id}")
    public Response update(
        @PathParam("id") Long id,
        @Valid CategoryDto dto
    ) {
        CategoryDto updated = categoryService.update(id, dto);
        return Response.ok(updated).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        categoryService.delete(id);
        return Response.noContent().build();
    }
}

