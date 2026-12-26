package tn.enit.touroperateur.paiement.resource;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import tn.enit.touroperateur.paiement.dto.OperationDto;
import tn.enit.touroperateur.paiement.dto.PaiementRequest;
import tn.enit.touroperateur.paiement.service.PaiementService;

@Path("/paiements")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PaiementResource {

    @Inject
    PaiementService service;

    @GET
    @Path("/{cle}")
    public OperationDto afficher(@PathParam("cle") String cle) {
        return OperationDto.de(service.trouver(cle));
    }

    @POST
    public void payer(@HeaderParam("Idempotency-Key") @NotBlank String cle, @Valid @NotNull PaiementRequest req) {
        service.payer(cle, req);
    }

    @DELETE
    @Path("/{cle}")
    public void annuler(@PathParam("cle") String cle) {
        service.annuler(cle);
    }
}
