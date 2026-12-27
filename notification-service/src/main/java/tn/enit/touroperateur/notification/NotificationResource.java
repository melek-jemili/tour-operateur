package tn.enit.touroperateur.notification;

import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/notifications")
@Produces(MediaType.APPLICATION_JSON)
public class NotificationResource {
    @GET
    public List<Notification> list(@QueryParam("bookingId") Long bookingId,
                                  @QueryParam("page") @DefaultValue("0") int page,
                                  @QueryParam("size") @DefaultValue("20") int size) {
        if (page < 0 || size < 1 || size > 100 || (bookingId != null && bookingId <= 0)) {
            throw new BadRequestException("page >= 0, size entre 1 et 100, bookingId > 0");
        }
        var query = bookingId == null
                ? Notification.findAll(Sort.descending("id"))
                : Notification.find("bookingId", Sort.descending("id"), bookingId);
        return query.page(Page.of(page, size)).list();
    }

    @GET
    @Path("/{id}")
    public Notification get(@PathParam("id") Long id) {
        Notification notification = Notification.findById(id);
        if (notification == null) throw new NotFoundException("Notification introuvable");
        return notification;
    }
}
