package io.quarkiverse.logbook.it;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.regex.Pattern;

import jakarta.ws.rs.core.MediaType;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
public class LogbookResourceTest {

    private static final String SECRET = "TopSecret";

    @Test
    void testHelloEndpoint() {
        clearApplicationLogs();
        given()
                .headers(Map.of("Authorization", SECRET))
                .accept(MediaType.TEXT_PLAIN)
                .when()
                .get("/logbook")
                .then()
                .statusCode(200)
                .body(is("Hello logbook"));

        final var logs = readApplicationLogs();
        final var compactLogs = compactJson(logs);
        assertTrue(compactLogs.contains("\"origin\":\"remote\"") && compactLogs.contains("\"type\":\"request\"")
                && compactLogs.contains("\"Authorization\":[\"XXX\"]"),
                "The server request should be logged as JSON with the authorization header obfuscated");
        assertTrue(compactLogs.contains("\"origin\":\"local\"") && compactLogs.contains("\"type\":\"response\"")
                && logs.contains("Hello logbook"), "The server response should be logged as JSON");
        assertFalse(logs.contains(SECRET), "The unredacted secret should not appear in Logbook entries");
        assertLogbookEntriesAreTrace(logs);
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
        clearApplicationLogs();
        given()
                .accept(MediaType.TEXT_PLAIN)
                .when()
                .get("/logbook/client")
                .then()
                .statusCode(200)
                .body(is("Client answered: Hello logbook"));

        final var logs = readApplicationLogs();
        final var compactLogs = compactJson(logs);
        assertTrue(compactLogs.contains("\"origin\":\"local\"") && compactLogs.contains("\"type\":\"request\"")
                && compactLogs.contains("secret=XXX"), "The outbound REST request should be logged as JSON and obfuscated");
        assertTrue(compactLogs.contains("\"origin\":\"remote\"") && compactLogs.contains("\"type\":\"response\"")
                && logs.contains("Hello logbook"), "The outbound REST response should be logged as JSON");
        assertEquals(correlationId(compactLogs, "local", "request"),
                correlationId(compactLogs, "remote", "response"),
                "The outbound REST request and response should share a correlation ID");
        assertFalse(logs.contains(SECRET), "The unredacted secret should not appear in Logbook entries");
        assertLogbookEntriesAreTrace(logs);
    }

    private void clearApplicationLogs() {
        given().when().delete("/test-support/logs").then().statusCode(204);
    }

    private String readApplicationLogs() {
        return given().when().get("/test-support/logs").then().statusCode(200).extract().asString();
    }

    private String compactJson(String logs) {
        return logs.replaceAll("\\s+", "");
    }

    private String correlationId(String logs, String origin, String type) {
        final var matcher = Pattern.compile("\"origin\":\"" + origin + "\",\"type\":\"" + type
                + "\",\"correlation\":\"([^\"]+)\"").matcher(logs);
        assertTrue(matcher.find(), "A " + origin + " " + type + " entry should have a correlation ID");
        return matcher.group(1);
    }

    private void assertLogbookEntriesAreTrace(String logs) {
        final var logbookEntries = logs.lines().filter(line -> line.contains("[org.zalando.logbook.Logbook]"));
        assertTrue(logbookEntries.allMatch(line -> line.contains("TRACE")), "Logbook exchanges should be written at TRACE");
    }

    @Test
    void testJson() {
        clearApplicationLogs();
        given()
                .contentType(MediaType.APPLICATION_JSON)
                .body(new JsonDto("Hello json", SECRET))
                .when().post("/logbook/json")
                .then()
                .statusCode(200)
                .body("message", is("Hello json"))
                .body("secret", is(SECRET));

        final var logs = readApplicationLogs();
        final var compactLogs = compactJson(logs);
        assertTrue(compactLogs.contains("\"origin\":\"remote\"") && compactLogs.contains("\"type\":\"request\"")
                && compactLogs.contains("\"secret\":\"XXX\""), "The JSON request body should be formatted and redacted");
        assertFalse(logs.contains(SECRET), "The unredacted JSON secret should not appear in Logbook entries");
        assertTrue(logs.contains("\n  \"origin\""),
                "The application JSON mapper customizer should format native Logbook entries");
        assertLogbookEntriesAreTrace(logs);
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
