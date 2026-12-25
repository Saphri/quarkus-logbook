package io.quarkiverse.logbook.it;

import jakarta.inject.Singleton;

import io.quarkus.jackson.JsonFactoryBuilderCustomizer;
import tools.jackson.core.json.JsonFactoryBuilder;
import tools.jackson.core.json.JsonReadFeature;

@Singleton
public class CustomJsonFactoryBuilderCustomizer implements JsonFactoryBuilderCustomizer {

    @Override
    public void customize(JsonFactoryBuilder builder) {
        builder.enable(JsonReadFeature.ALLOW_SINGLE_QUOTES);
    }
}
