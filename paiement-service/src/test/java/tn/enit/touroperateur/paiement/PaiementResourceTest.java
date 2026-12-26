package tn.enit.touroperateur.paiement;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

@QuarkusTest
class PaiementResourceTest {

    private static final String PROBLEM = "application/problem+json";

    private String compte;
    private String cle;

    @BeforeEach
    void preparer() {
        compte = "C-" + UUID.randomUUID();
        cle = "booking-" + UUID.randomUUID() + "-payment";
        assertEquals(201, creerCompte(compte, "1000").statusCode());
    }

    @Test
    void payerDebiteEtSeConsulte() {
        assertEquals(204, payer(cle, compte, "200").statusCode());

        assertSolde(800);
        given().get("/paiements/" + cle).then().statusCode(200)
                .body("type", equalTo("PAIEMENT")).body("statut", equalTo("EFFECTUE"))
                .body("compte", equalTo(compte)).body("montant", equalTo(200f))
                .body("dateCreation", notNullValue());
    }

    @Test
    void rejouerLaMemeDemandeNeDebiteQuUneFois() {
        payer(cle, compte, "200");
        assertEquals(204, payer(cle, compte, "200.00").statusCode());
        assertSolde(800);
    }

    @Test
    void memeCleAvecUnAutreMontantEstRefusee() {
        payer(cle, compte, "200");
        payer(cle, compte, "300").then().statusCode(422).contentType(PROBLEM);
        assertSolde(800);
    }

    @Test
    void memeCleAvecUnAutreCompteEstRefusee() {
        payer(cle, compte, "200");
        String autre = compte + "-bis";
        creerCompte(autre, "1000");
        assertEquals(422, payer(cle, autre, "200").statusCode());
    }

    @Test
    void soldeInsuffisant() {
        payer(cle, compte, "5000").then().statusCode(409).contentType(PROBLEM)
                .body("status", equalTo(409)).body("detail", equalTo("Solde insuffisant"));
        assertSolde(1000);
        given().get("/paiements/" + cle).then().statusCode(404);
    }

    @Test
    void demandesInvalides() {
        payer(cle, compte, "-1").then().statusCode(400).contentType(PROBLEM).body("detail", containsString("montant"));
        assertEquals(400, payer(cle, compte, "1.005").statusCode());
        payer(cle, compte, "\"abc\"").then().statusCode(400).contentType(PROBLEM);
        assertEquals(400, payer(cle, "", "10").statusCode());
        given().contentType(ContentType.JSON).body("{\"compte\":\"" + compte + "\",\"montant\":10}")
                .post("/paiements").then().statusCode(400).contentType(PROBLEM);
        payer(cle, "inconnu", "10").then().statusCode(404).contentType(PROBLEM);
        assertSolde(1000);
    }

    @Test
    void annulerRembourseUneSeuleFois() {
        payer(cle, compte, "200");
        assertEquals(204, annuler(cle).statusCode());
        assertEquals(204, annuler(cle).statusCode());

        assertSolde(1000);
        given().get("/paiements/" + cle).then().statusCode(200)
                .body("statut", equalTo("ANNULE")).body("dateAnnulation", notNullValue());
    }

    @Test
    void unPaiementEnRetardApresAnnulationEstRefuse() {
        assertEquals(204, annuler(cle).statusCode());
        assertEquals(409, payer(cle, compte, "200").statusCode());
        assertSolde(1000);
    }

    @Test
    void annulationsSimultaneesNeRemboursentQuUneFois() throws Exception {
        payer(cle, compte, "200");
        assertEquals(Collections.nCopies(8, 204), enParallele(8, () -> annuler(cle).statusCode()));
        assertSolde(1000);
    }

    @Test
    void paiementsIdentiquesSimultanesNeDebitentQuUneFois() throws Exception {
        assertEquals(Collections.nCopies(8, 204), enParallele(8, () -> payer(cle, compte, "200").statusCode()));
        assertSolde(800);
    }

    @Test
    void creditsSimultanesSontTousComptes() throws Exception {
        assertEquals(Collections.nCopies(8, 200), enParallele(8, () -> mouvement("credit", "10").statusCode()));
        assertSolde(1080);
    }

    @Test
    void historiqueDuCompte() {
        mouvement("credit", "50");
        mouvement("debit", "30");
        payer(cle, compte, "200");

        given().get("/comptes/" + compte + "/operations").then().statusCode(200)
                .body("type", contains("PAIEMENT", "DEBIT", "CREDIT"));
        given().get("/comptes/inconnu/operations").then().statusCode(404);
    }

    @Test
    void erreursSurLesComptes() {
        creerCompte(compte, "10").then().statusCode(409).contentType(PROBLEM);
        mouvement("debit", "5000").then().statusCode(409).contentType(PROBLEM);
        mouvement("credit", "-5").then().statusCode(400).contentType(PROBLEM);
        assertSolde(1000);
    }

    @Test
    void unCompteAvecUnPaiementActifNeSeSupprimePas() {
        payer(cle, compte, "200");
        assertEquals(409, given().delete("/comptes/" + compte).statusCode());
        annuler(cle);
        assertEquals(204, given().delete("/comptes/" + compte).statusCode());
    }

    private Response creerCompte(String numero, String solde) {
        return given().contentType(ContentType.JSON)
                .body("{\"numero\":\"" + numero + "\",\"solde\":" + solde + "}").post("/comptes");
    }

    private Response payer(String cle, String compte, String montant) {
        return given().contentType(ContentType.JSON).header("Idempotency-Key", cle)
                .body("{\"compte\":\"" + compte + "\",\"montant\":" + montant + "}").post("/paiements");
    }

    private Response annuler(String cle) {
        return given().delete("/paiements/" + cle);
    }

    private Response mouvement(String sens, String montant) {
        return given().contentType(ContentType.JSON).queryParam("montant", montant)
                .post("/comptes/" + compte + "/" + sens);
    }

    private void assertSolde(int attendu) {
        float solde = given().get("/comptes/" + compte).then().statusCode(200).extract().jsonPath().getFloat("solde");
        assertEquals(attendu, solde, 0.001);
    }

    private List<Integer> enParallele(int n, Callable<Integer> appel) throws Exception {
        CountDownLatch depart = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(n)) {
            List<Future<Integer>> futurs = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                futurs.add(pool.submit(() -> {
                    depart.await();
                    return appel.call();
                }));
            }
            depart.countDown();
            List<Integer> statuts = new ArrayList<>();
            for (Future<Integer> f : futurs) {
                statuts.add(f.get());
            }
            return statuts;
        }
    }
}
