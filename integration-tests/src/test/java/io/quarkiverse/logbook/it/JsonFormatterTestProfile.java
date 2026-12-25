package io.quarkiverse.logbook.it;

import java.util.Map;

import io.quarkus.test.junit.QuarkusTestProfile;

public class JsonFormatterTestProfile implements QuarkusTestProfile {

    @Override
    public Map<String, String> getConfigOverrides() {
        return Map.of("quarkus.logbook.format.style", "json");
    }
}
