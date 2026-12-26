package tn.enit.touroperateur.paiement.error;

import java.util.stream.Collectors;

import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import com.fasterxml.jackson.databind.exc.MismatchedInputException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

/** Donne le meme format a toutes les erreurs 4xx de l'API. */
public class ErreursMapper {

    @ServerExceptionMapper
    public Response http(WebApplicationException e, UriInfo uri) {
        int status = e.getResponse().getStatus();
        if (status < 400 || e.getResponse().hasEntity()) {
            return e.getResponse();
        }
        return Problem.reponse(status, e.getMessage(), uri.getPath());
    }

    @ServerExceptionMapper
    public Response validation(ConstraintViolationException e, UriInfo uri) {
        String detail = e.getConstraintViolations().stream()
                .map(v -> champ(v) + " : " + v.getMessage())
                .sorted()
                .collect(Collectors.joining(" ; "));
        return Problem.reponse(400, detail, uri.getPath());
    }

    @ServerExceptionMapper
    public Response json(MismatchedInputException e, UriInfo uri) {
        return Problem.reponse(400, "Corps JSON invalide", uri.getPath());
    }

    /** Deux requetes simultanees ont cree la meme cle ou le meme numero de compte : la seconde echoue. */
    @ServerExceptionMapper
    public Response conflit(org.hibernate.exception.ConstraintViolationException e, UriInfo uri) {
        return Problem.reponse(409, "Conflit avec une requete simultanee", uri.getPath());
    }

    private static String champ(ConstraintViolation<?> v) {
        String nom = "";
        for (Path.Node noeud : v.getPropertyPath()) {
            nom = noeud.getName();
        }
        return nom;
    }
}
