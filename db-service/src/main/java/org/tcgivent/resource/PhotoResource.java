package org.tcgivent.resource;

import jakarta.inject.Inject;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.CacheControl;
import jakarta.ws.rs.core.Response;
import org.tcgivent.service.PhotoService;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;

@Path("/api/photos")
@PermitAll
public class PhotoResource {

    private static final Map<String, String> MIME = Map.of(
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png",
            "webp", "image/webp");

    @Inject
    PhotoService photoService;

    @GET
    @Path("/{subDir}/{name}")
    @Produces({ "image/jpeg", "image/png", "image/webp" })
    public Response get(@PathParam("subDir") String subDir, @PathParam("name") String name) throws IOException {
        var path = photoService.resolve(subDir, name);
        String ext = name.substring(name.lastIndexOf('.') + 1).toLowerCase();
        CacheControl cache = new CacheControl();
        cache.setMaxAge(2592000);
        return Response.ok(Files.readAllBytes(path))
                .type(MIME.getOrDefault(ext, "application/octet-stream"))
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(cache)
                .build();
    }
}
