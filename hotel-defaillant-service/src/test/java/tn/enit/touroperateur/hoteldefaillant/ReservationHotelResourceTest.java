package tn.enit.touroperateur.hoteldefaillant;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.notNullValue;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class ReservationHotelResourceTest {

    private static final String BASE = "/hotel";

    private String corps(String nomHotel, int nombreChambres, String typeChambre) {
        return "{\"nomHotel\":\"" + nomHotel + "\","
                + "\"nombreChambres\":" + nombreChambres + ","
                + "\"typeChambre\":\"" + typeChambre + "\"}";
    }

    private String creer(String nomHotel, int nombreChambres, String typeChambre) {
        return given()
                .contentType("application/json")
                .body(corps(nomHotel, nombreChambres, typeChambre))
                .when().post(BASE)
                .then().extract().path("reference");
    }

    @Test
    void creationRetourne201EtEnteteLocation() {
        given()
                .contentType("application/json")
                .body(corps("Hotel Creation", 5, "DOUBLE"))
                .when().post(BASE)
                .then().statusCode(201).header("Location", notNullValue());
    }

    @Test
    void creationGenereUneReference() {
        given()
                .contentType("application/json")
                .body(corps("Hotel Reference", 3, "SIMPLE"))
                .when().post(BASE)
                .then().statusCode(anyOf(is(200), is(201)))
                .body("reference", matchesPattern("HOTEL-\\d+"));
    }

    @Test
    void listeRetourne200() {
        given()
                .when().get(BASE)
                .then().statusCode(200);
    }

    @Test
    void afficherReservationExistanteRetourne200() {
        String reference = creer("Hotel Affichage", 3, "SIMPLE");

        given()
                .when().get(BASE + "/" + reference)
                .then().statusCode(200)
                .body("reference", is(reference))
                .body("nomHotel", is("Hotel Affichage"));
    }

    @Test
    void referenceInconnueRetourne404() {
        given()
                .when().get(BASE + "/HOTEL-999999")
                .then().statusCode(404);
    }

    @Test
    void requeteInvalideRetourne400() {
        given()
                .contentType("application/json")
                .body("{\"nombreChambres\":0}")
                .when().post(BASE)
                .then().statusCode(400);
    }

    @Test
    void typeChambreInconnuRetourne400() {
        given()
                .contentType("application/json")
                .body(corps("Hotel Type Inconnu", 1, "TRIPLE"))
                .when().post(BASE)
                .then().statusCode(400);
    }

    @Test
    void modificationPartielleNeDetruitPasLesChamps() {
        String reference = creer("Hotel Modification", 4, "SUITE");

        given()
                .contentType("application/json")
                .body("{\"nombreChambres\":8}")
                .when().put(BASE + "/" + reference)
                .then().statusCode(200);

        given()
                .when().get(BASE + "/" + reference)
                .then().body("nomHotel", is("Hotel Modification"));
    }

    @Test
    void modificationMetAJourLesChamps() {
        String reference = creer("Hotel Avant", 4, "SIMPLE");

        given()
                .contentType("application/json")
                .body(corps("Hotel Apres", 9, "SUITE"))
                .when().put(BASE + "/" + reference)
                .then().statusCode(200)
                .body("nomHotel", is("Hotel Apres"))
                .body("nombreChambres", is(9));
    }

    @Test
    void suppressionRetourne204() {
        String reference = creer("Hotel Suppression", 2, "DOUBLE");

        given()
                .when().delete(BASE + "/" + reference)
                .then().statusCode(204);
    }

    @Test
    void suppressionReferenceInconnueRetourne404() {
        given()
                .when().delete(BASE + "/HOTEL-999998")
                .then().statusCode(404);
    }
}
