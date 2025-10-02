package ie.dpd.resource;

import ie.dpd.model.TaskSummary;
import ie.dpd.repository.SummaryRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.sql.SQLException;

@Path("/summaries")
@RequestScoped
public class SummaryResource {

    @Inject
    private SummaryRepository summaryRepository;

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    public Response generateSummary() {
        try {
            TaskSummary created = summaryRepository.generateAndSaveSummary();
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (SQLException e) {
            e.printStackTrace();
            return Response.serverError().entity("Error generating summary").build();
        }
    }
}


