package tn.enit.touroperateur.vol;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class ReservationVolResourceTest {

    private final List<String> referencesCreees = new ArrayList<>();

    private String creerReservation(String json) {
        String reference = given().contentType("application/json").body(json)
                .when().post("/vol")
                .then().statusCode(201)
                .header("Location", matchesPattern("http://.*/vol/VOL-[0-9]+"))
                .body("reference", matchesPattern("VOL-[0-9]+"))
                .body("$", not(hasKey("id")))
                .extract().path("reference");
        referencesCreees.add(reference);
        return reference;
    }

    @AfterEach
    void nettoyer() {
        // Supprimer uniquement les reservations creees par ce test.
        for (String reference : referencesCreees) {
            given().when().delete("/vol/" + reference);
        }
    }

    @Test
    void cycleCompletReservation() {
        String reference = creerReservation("""
                {"numeroVol":"TU123", "nombreSieges":2, "dateVol":"2026-12-20"}
                """);

        given().when().get("/vol/" + reference)
                .then().statusCode(200)
                .body("numeroVol", equalTo("TU123"))
                .body("nombreSieges", equalTo(2))
                .body("dateVol", equalTo("2026-12-20"));

        given().when().get("/vol")
                .then().statusCode(200)
                .body("reference", hasItem(reference))
                .body("find { it.reference == '" + reference + "' }.dateVol", equalTo("2026-12-20"));

        given().contentType("application/json").body("""
                {"numeroVol":"TU456", "nombreSieges":3, "dateVol":"2026-12-22", "reference":"VOL-FAUSSE", "id":1}
                """)
                .when().put("/vol/" + reference)
                .then().statusCode(200)
                .body("reference", equalTo(reference));

        // Une nouvelle lecture verifie que la modification est bien enregistree en base.
        given().when().get("/vol/" + reference)
                .then().statusCode(200)
                .body("numeroVol", equalTo("TU456"))
                .body("nombreSieges", equalTo(3))
                .body("dateVol", equalTo("2026-12-22"))
                .body("reference", equalTo(reference));

        given().when().delete("/vol/" + reference)
                .then().statusCode(204);

        given().when().get("/vol/" + reference)
                .then().statusCode(404);
    }

    @Test
    void dateFacultativeEtAjoutUlterieur() {
        String reference = creerReservation("""
                {"numeroVol":"TU123", "nombreSieges":2}
                """);

        given().when().get("/vol/" + reference)
                .then().statusCode(200)
                .body("dateVol", nullValue());

        given().contentType("application/json").body("""
                {"numeroVol":"TU123", "nombreSieges":2, "dateVol":"2026-12-20"}
                """)
                .when().put("/vol/" + reference).then().statusCode(200);

        given().when().get("/vol/" + reference)
                .then().statusCode(200)
                .body("dateVol", equalTo("2026-12-20"));

        given().contentType("application/json").body("""
                {"numeroVol":"TU123", "nombreSieges":2, "dateVol":null}
                """)
                .when().put("/vol/" + reference).then().statusCode(200);

        given().when().get("/vol/" + reference)
                .then().statusCode(200)
                .body("dateVol", nullValue());
    }

    @Test
    void refuserDateMalFormatee() {
        given().contentType("application/json").body("""
                {"numeroVol":"TU123", "nombreSieges":2, "dateVol":"20/12/2026"}
                """)
                .when().post("/vol").then().statusCode(400);

        String reference = creerReservation("""
                {"numeroVol":"TU123", "nombreSieges":2, "dateVol":"2026-12-20"}
                """);

        given().contentType("application/json").body("""
                {"numeroVol":"TU456", "nombreSieges":3, "dateVol":"date-invalide"}
                """)
                .when().put("/vol/" + reference).then().statusCode(400);

        given().when().get("/vol/" + reference)
                .then().statusCode(200)
                .body("numeroVol", equalTo("TU123"))
                .body("nombreSieges", equalTo(2))
                .body("dateVol", equalTo("2026-12-20"));
    }

    @Test
    void creationGenereLaReferenceEtLeLien() {
        String reference = creerReservation("""
                {"numeroVol":"TU123", "nombreSieges":1, "id":-1, "reference":"VOL-FAUSSE"}
                """);

        given().when().get("/vol/" + reference)
                .then().statusCode(200)
                .body("reference", not(equalTo("VOL-FAUSSE")));

        String autreReference = creerReservation("""
                {"numeroVol":"TU123", "nombreSieges":1}
                """);
        given().when().get("/vol")
                .then().statusCode(200)
                .body("reference", hasItem(autreReference))
                .body("reference", hasItem(reference));
    }

    @Test
    void refuserCreationInvalide() {
        String[] corpsInvalides = {
                "{}",
                "null",
                "{\"numeroVol\":\"   \",\"nombreSieges\":1}",
                "{\"nombreSieges\":1}",
                "{\"numeroVol\":\"TU123\"}",
                "{\"numeroVol\":\"TU123\",\"nombreSieges\":null}",
                "{\"numeroVol\":\"TU123\",\"nombreSieges\":0}",
                "{\"numeroVol\":\"TU123\",\"nombreSieges\":-2}",
                "{\"numeroVol\":\"" + "T".repeat(256) + "\",\"nombreSieges\":1}"
        };
        for (String json : corpsInvalides) {
            given().contentType("application/json").body(json)
                    .when().post("/vol").then().statusCode(400);
        }
    }

    @Test
    void refuserModificationInvalideSansChangerLaReservation() {
        String reference = creerReservation("""
                {"numeroVol":"TU123", "nombreSieges":2}
                """);

        given().contentType("application/json").body("""
                {"numeroVol":"TU456", "nombreSieges":0}
                """)
                .when().put("/vol/" + reference).then().statusCode(400);

        given().contentType("application/json").body("null")
                .when().put("/vol/" + reference).then().statusCode(400);

        given().when().get("/vol/" + reference)
                .then().statusCode(200)
                .body("numeroVol", equalTo("TU123"))
                .body("nombreSieges", equalTo(2));
    }

    @Test
    void referenceInconnue() {
        given().when().get("/vol/VOL-INCONNUE").then().statusCode(404);

        given().contentType("application/json").body("""
                {"numeroVol":"TU123", "nombreSieges":2}
                """)
                .when().put("/vol/VOL-INCONNUE").then().statusCode(404);

        given().when().delete("/vol/VOL-INCONNUE").then().statusCode(404);
    }
}
