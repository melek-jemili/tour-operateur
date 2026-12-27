package tn.enit.touroperateur.notification;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

@QuarkusTest
class NotificationTest {
    @Inject BookingEventConsumer consumer;

    @Test
    void consumesExistingEventAndDeduplicates() throws Exception {
        consumer.consume("{\"bookingId\":71,\"status\":\"CONFIRMED\"}");
        consumer.consume("{\"bookingId\":71,\"status\":\"CONFIRMED\"}");
        consumer.consume("{\"bookingId\":71,\"status\":\"CANCELLED\"}");
        given().queryParam("bookingId", 71).get("/notifications").then().statusCode(200)
                .body("size()", is(2)).body("status", contains("CANCELLED", "CONFIRMED"))
                .body("message[1]", containsString("BOOK-71"));
    }

    @Test
    void ignoresIntermediateStatusAndRejectsInvalidEvent() throws Exception {
        consumer.consume("{\"bookingId\":72,\"status\":\"PENDING\"}");
        given().queryParam("bookingId", 72).get("/notifications").then().statusCode(200).body("size()", is(0));
        assertThrows(IllegalArgumentException.class,
                () -> consumer.consume("{\"bookingId\":null,\"status\":\"CONFIRMED\"}"));
        given().get("/notifications?size=101").then().statusCode(400);
        given().get("/notifications/999999").then().statusCode(404);
    }
}
