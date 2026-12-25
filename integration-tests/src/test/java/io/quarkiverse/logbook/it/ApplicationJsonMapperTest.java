package io.quarkiverse.logbook.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
    void applicationMapperReplacesTheFrameworkDefaultAndIsUsedForJsonFormatting() throws Exception {
        final Map<String, Object> content = Map.of("message", "application mapper");

        assertEquals("{\"message\":\"application mapper\"}", jsonMapper.writeValueAsString(content));
        final var formatted = httpLogFormatter.format(JsonMapperTestSupport.precorrelation(),
                JsonMapperTestSupport.jsonRequest());
        assertFalse(formatted.contains("\n"));
        assertTrue(formatted.contains("formatted"));
    }
}
