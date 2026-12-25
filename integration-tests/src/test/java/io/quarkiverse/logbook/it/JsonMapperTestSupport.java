package io.quarkiverse.logbook.it;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import org.zalando.logbook.Correlation;
import org.zalando.logbook.HttpHeaders;
import org.zalando.logbook.HttpRequest;
import org.zalando.logbook.Origin;
import org.zalando.logbook.Precorrelation;

final class JsonMapperTestSupport {

    private JsonMapperTestSupport() {
    }

    static HttpRequest jsonRequest() {
        return new HttpRequest() {

            @Override
            public String getRemote() {
                return "127.0.0.1";
            }

            @Override
            public String getMethod() {
                return "POST";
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
                return "/json";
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
                return HttpHeaders.of("Content-Type", "application/json");
            }

            @Override
            public byte[] getBody() {
                return "{\"message\":\"formatted\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8);
            }

            @Override
            public HttpRequest withBody() throws IOException {
                return this;
            }

            @Override
            public HttpRequest withoutBody() {
                return this;
            }
        };
    }

    static Precorrelation precorrelation() {
        return new Precorrelation() {

            @Override
            public String getId() {
                return "mapper-test";
            }

            @Override
            public Instant getStart() {
                return Instant.EPOCH;
            }

            @Override
            public Correlation correlate() {
                return new Correlation() {

                    @Override
                    public String getId() {
                        return "mapper-test";
                    }

                    @Override
                    public Instant getStart() {
                        return Instant.EPOCH;
                    }

                    @Override
                    public Instant getEnd() {
                        return Instant.EPOCH;
                    }

                    @Override
                    public Duration getDuration() {
                        return Duration.ZERO;
                    }
                };
            }
        };
    }
}
