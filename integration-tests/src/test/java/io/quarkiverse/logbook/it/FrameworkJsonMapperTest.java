package io.quarkiverse.logbook.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import org.zalando.logbook.HttpHeaders;
import org.zalando.logbook.HttpLogFormatter;
import org.zalando.logbook.HttpRequest;
import org.zalando.logbook.Origin;
import org.zalando.logbook.attributes.AttributeExtractor;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import tools.jackson.databind.json.JsonMapper;

@QuarkusTest
@TestProfile(JsonFormatterTestProfile.class)
class FrameworkJsonMapperTest {

    @Inject
    JsonMapper jsonMapper;

    @Inject
    HttpLogFormatter httpLogFormatter;

    @Inject
    AttributeExtractor attributeExtractor;

    @Test
    void quarkusCustomizerConfiguresTheMapperUsedByJsonFormatting() throws Exception {
        final Map<String, Object> content = Map.of("message", "customized");

        assertTrue(jsonMapper.writeValueAsString(content).contains("\n"));
        assertTrue(httpLogFormatter.format(JsonMapperTestSupport.precorrelation(),
                JsonMapperTestSupport.jsonRequest()).contains("\n"));
    }

    @Test
    void jwtClaimsAreExtractedThroughTheConfiguredJsonMapper() {
        final var request = new JwtRequest();

        assertEquals("alice", attributeExtractor.extract(request).get("Principal"));
        assertEquals("123", attributeExtractor.extract(request).get("iat"));
    }

    private static final class JwtRequest implements HttpRequest {

        private static final String JWT = "Bearer eyJhbGciOiJub25lIn0.eyJzdWIiOiJhbGljZSIsImlhdCI6MTIzfQ.signature";

        @Override
        public String getRemote() {
            return "127.0.0.1";
        }

        @Override
        public String getMethod() {
            return "GET";
        }

        @Override
        public String getScheme() {
            return "http";
        }

        @Override
        public String getHost() {
            return "localhost";
        }

        @Override
        public Optional<Integer> getPort() {
            return Optional.of(8080);
        }

        @Override
        public String getPath() {
            return "/";
        }

        @Override
        public String getQuery() {
            return "";
        }

        @Override
        public Origin getOrigin() {
            return Origin.LOCAL;
        }

        @Override
        public HttpHeaders getHeaders() {
            return HttpHeaders.of("Authorization", JWT);
        }

        @Override
        public byte[] getBody() {
            return new byte[0];
        }

        @Override
        public HttpRequest withBody() throws IOException {
            return this;
        }

        @Override
        public HttpRequest withoutBody() {
            return this;
        }
    }
}
