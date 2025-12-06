package se.lab.search_service.client;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import se.lab.search_service.dto.PatientDto;

import java.util.List;

@Path("/api/patients")
@RegisterRestClient(configKey = "patient-api")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface PatientClient {

    @GET
    Uni<List<PatientDto>> getAll();

    @GET
    @Path("/{id}")
    Uni<PatientDto> getById(@PathParam("id") Long id);

    // behövs i patient-service (lägg till om du inte har)
    @GET
    Uni<List<PatientDto>> searchByName(@QueryParam("name") String name);

    @GET
    Uni<PatientDto> findBySsn(@QueryParam("ssn") String ssn);
}
