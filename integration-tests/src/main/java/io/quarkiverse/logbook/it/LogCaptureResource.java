package io.quarkiverse.logbook.it;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Test-only HTTP seam for observing logs written by the application process.
 */
@jakarta.ws.rs.Path("/test-support/logs")
@ApplicationScoped
@Produces(MediaType.TEXT_PLAIN)
public class LogCaptureResource {

    @ConfigProperty(name = "quarkus.log.file.path")
    String logFilePath;

    @GET
    public String logs() throws IOException {
        return Files.readString(Path.of(logFilePath));
    }

    @DELETE
    public Response clear() throws IOException {
        Files.writeString(Path.of(logFilePath), "");
        return Response.noContent().build();
    }
}
