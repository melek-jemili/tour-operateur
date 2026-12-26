package tn.enit.touroperateur.paiement.error;

import jakarta.ws.rs.core.Response;

/** Corps d'erreur standard (RFC 9457, application/problem+json). */
public record Problem(String type, String title, int status, String detail, String instance) {

    static final String MEDIA_TYPE = "application/problem+json";

    static Response reponse(int status, String detail, String chemin) {
        Response.StatusType connu = Response.Status.fromStatusCode(status);
        String titre = connu != null ? connu.getReasonPhrase() : status == 422 ? "Unprocessable Content" : "Erreur";
        return Response.status(status)
                .type(MEDIA_TYPE)
                .entity(new Problem("about:blank", titre, status, detail, chemin))
                .build();
    }
}
