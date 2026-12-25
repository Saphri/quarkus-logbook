package io.quarkiverse.logbook.it;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Map;
import java.util.logging.LogRecord;
import java.util.stream.Collectors;

import jakarta.ws.rs.core.MediaType;

import org.jboss.logmanager.Level;
import org.jboss.logmanager.Logger;
import org.jboss.logmanager.handlers.QueueHandler;
import org.junit.jupiter.api.Test;
import org.zalando.logbook.Logbook;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
public class LogbookResourceTest {

    private static final String SECRET = "TopSecret";

    @Test
    void testHelloEndpoint() {
        given()
                .headers(Map.of("Authorization", SECRET))
                .accept(MediaType.TEXT_PLAIN)
                .when()
                .get("/logbook")
                .then()
                .statusCode(200)
                .body(is("Hello logbook"));
    }

    @Test
    void testBadRequest() {
        given()
                .queryParam("access_token", SECRET)
                .when().get("/logbook/bad-request")
                .then()
                .statusCode(400);
    }

    @Test
    void testError() {
        given()
                .when().get("/logbook/error")
                .then()
                .statusCode(500);
    }

    @Test
    void testViaClient() {
        given()
                .accept(MediaType.TEXT_PLAIN)
                .when()
                .get("/logbook/client")
                .then()
                .statusCode(200)
                .body(is("Client answered: Hello logbook"));
    }

    @Test
    void testRestClientExchangeIsLoggedByLogbook() {
        final var logger = Logger.getLogger(Logbook.class.getName());
        final var handler = new QueueHandler(20);
        handler.setLevel(Level.TRACE);
        logger.addHandler(handler);
        try {
            given()
                    .accept(MediaType.TEXT_PLAIN)
                    .when()
                    .get("/logbook/client")
                    .then()
                    .statusCode(200)
                    .body(is("Client answered: Hello logbook"));

            final var records = handler.getQueue();
            final var messages = Arrays.stream(records)
                    .map(LogRecord::getMessage)
                    .collect(Collectors.joining("\n"));
            assertTrue(messages.contains("origin=local type=request") && messages.contains("secret=XXX"),
                    "The outbound REST request should be logged and obfuscated");
            assertTrue(messages.contains("origin=remote type=response") && messages.contains("Hello logbook"),
                    "The outbound REST response should be logged");
            assertFalse(messages.contains(SECRET), "The unredacted secret should not appear in Logbook entries");
            assertFalse(Arrays.stream(records).anyMatch(record -> record.getLevel() != Level.TRACE),
                    "Logbook exchanges should be written at TRACE");
        } finally {
            logger.removeHandler(handler);
        }
    }

    @Test
    void testJson() {
        given()
                .contentType(MediaType.APPLICATION_JSON)
                .body(new JsonDto("Hello json", SECRET))
                .when().post("/logbook/json")
                .then()
                .statusCode(200)
                .body("message", is("Hello json"))
                .body("secret", is(SECRET));
    }

    @Test
    void testForm() {
        given()
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .formParam("password", SECRET)
                .when().post("/logbook/form")
                .then()
                .statusCode(200)
                .body(is("secret submitted"));
    }
}
