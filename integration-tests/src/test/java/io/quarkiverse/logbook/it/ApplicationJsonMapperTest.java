package io.quarkiverse.logbook.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import org.zalando.logbook.HttpLogFormatter;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import tools.jackson.databind.json.JsonMapper;

@QuarkusTest
@TestProfile(ApplicationJsonMapperTestProfile.class)
class ApplicationJsonMapperTest {

    @Inject
    JsonMapper jsonMapper;

    @Inject
    HttpLogFormatter httpLogFormatter;

    @Test
    void applicationMapperReplacesTheFrameworkDefaultAndStillAppliesCustomizers() throws Exception {
        final Map<String, Object> content = Map.of("message", "application mapper");

        assertTrue(jsonMapper.writeValueAsString(content).contains("\n"));
        assertEquals("factory customization",
                jsonMapper.readValue("{'message':'factory customization'}", Map.class).get("message"));
        final var formatted = httpLogFormatter.format(JsonMapperTestSupport.precorrelation(),
                JsonMapperTestSupport.jsonRequest());
        assertTrue(formatted.contains("\n"));
        assertTrue(formatted.contains("formatted"));
    }
}
