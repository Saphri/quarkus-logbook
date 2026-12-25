# Quarkus-owned Jackson 3 JSON mapper

**Status:** Accepted for the Quarkus 4 line. Supersedes the earlier decision to provide an extension-owned default mapper.

The extension's JSON formatter and JWT attribute extractors use the same CDI `tools.jackson.databind.json.JsonMapper`. On the Quarkus 4 line, `quarkus-rest-jackson` provides that Jackson 3 mapper and applies Quarkus Jackson configuration and `JsonMapperBuilderCustomizer` beans. The extension therefore does not produce its own default `JsonMapper`; its formatter and extractor providers inject the framework bean instead. The Quarkus BOM owns the Jackson 3 databind version.

An application may provide a CDI `JsonMapper` bean to replace the framework default. If that application producer constructs the mapper itself, Quarkus documents that it must inject and apply the available `JsonFactoryBuilderCustomizer` and `JsonMapperBuilderCustomizer` beans in sorted order; otherwise customizations from Quarkus and other extensions are bypassed. This requirement belongs to the application-owned producer, not to the Logbook extension.

The direct Jackson 3 dependency remains at the API boundary because Logbook's formatter and JWT extractors consume Jackson 3 types. The Jackson 2 annotations pin remains separate: Jackson 3 databind introspects Jackson 2 annotations at runtime, and the Logbook JSON body redaction filter relies on that compatibility. The existing redaction tests guard this behavior.
