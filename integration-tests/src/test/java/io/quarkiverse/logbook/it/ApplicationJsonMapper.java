package io.quarkiverse.logbook.it;

import jakarta.enterprise.inject.Alternative;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;

import tools.jackson.databind.json.JsonMapper;

@Alternative
public class ApplicationJsonMapper {

    @Produces
    @Singleton
    public JsonMapper jsonMapper() {
        return JsonMapper.builder().build();
    }
}
