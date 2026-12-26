package tn.enit.touroperateur.paiement.resource;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.enit.touroperateur.paiement.dto.OperationDto;
import tn.enit.touroperateur.paiement.entity.Compte;
import tn.enit.touroperateur.paiement.service.CompteService;

@Path("/comptes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CompteResource {

    @Inject
    CompteService service;

    @GET
    public List<Compte> lister() {
        return service.lister();
    }

    @GET
    @Path("/{numero}")
    public Compte afficher(@PathParam("numero") String numero) {
        return service.trouver(numero);
    }

    @GET
    @Path("/{numero}/operations")
    public List<OperationDto> historique(@PathParam("numero") String numero) {
        return service.historique(numero).stream().map(OperationDto::de).toList();
    }

    @POST
    public Response creer(@Valid @NotNull Compte compte, @Context UriInfo uriInfo) {
        Compte compteCree = service.creer(compte);
        URI location = uriInfo.getAbsolutePathBuilder().path(compteCree.getNumero()).build();
        return Response.created(location).entity(compteCree).build();
    }

    @POST
    @Path("/{numero}/credit")
    public Compte crediter(@PathParam("numero") String numero, @QueryParam("montant") BigDecimal montant) {
        return service.crediter(numero, montant);
    }

    @POST
    @Path("/{numero}/debit")
    public Compte debiter(@PathParam("numero") String numero, @QueryParam("montant") BigDecimal montant) {
        return service.debiter(numero, montant);
    }

    @DELETE
    @Path("/{numero}")
    public Response supprimer(@PathParam("numero") String numero) {
        service.supprimer(numero);
        return Response.noContent().build();
    }
}
