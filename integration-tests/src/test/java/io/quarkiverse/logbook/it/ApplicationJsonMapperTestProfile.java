package io.quarkiverse.logbook.it;

import java.util.Map;

import io.quarkus.test.junit.QuarkusTestProfile;

public class ApplicationJsonMapperTestProfile implements QuarkusTestProfile {

    @Override
    public String getConfigProfile() {
        return "mapper-replacement";
    }

    @Override
    public Map<String, String> getConfigOverrides() {
        return Map.of(
                "quarkus.arc.selected-alternatives", ApplicationJsonMapper.class.getName(),
                "quarkus.logbook.format.style", "json");
    }
}
