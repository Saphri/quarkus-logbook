package io.quarkiverse.logbook.it;

import java.util.List;

import jakarta.enterprise.inject.Alternative;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;

import io.quarkus.arc.All;
import io.quarkus.jackson.JsonFactoryBuilderCustomizer;
import io.quarkus.jackson.JsonMapperBuilderCustomizer;
import tools.jackson.core.json.JsonFactory;
import tools.jackson.core.json.JsonFactoryBuilder;
import tools.jackson.databind.json.JsonMapper;

@Alternative
public class ApplicationJsonMapper {

    @Produces
    @Singleton
    public JsonMapper jsonMapper(@All List<JsonMapperBuilderCustomizer> customizers,
            @All List<JsonFactoryBuilderCustomizer> factoryCustomizers) {
        final JsonFactoryBuilder factoryBuilder = JsonFactory.builder();
        factoryCustomizers.stream().sorted().forEach(customizer -> customizer.customize(factoryBuilder));

        final JsonMapper.Builder builder = JsonMapper.builder(factoryBuilder.build());
        customizers.stream().sorted().forEach(customizer -> customizer.customize(builder));

        return builder.build();
    }
}
