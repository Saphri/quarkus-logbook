# Quarkus Logbook

[![Version](https://img.shields.io/maven-central/v/io.quarkiverse.logbook/quarkus-logbook?logo=apache-maven&style=flat-square)](https://central.sonatype.com/artifact/io.quarkiverse.logbook/quarkus-logbook-parent)

## Introduction

This extension integrates [Zalando Logbook](https://github.com/zalando/logbook) with [Quarkus](https://quarkus.io/). Logbook is an extensible Java library for HTTP request and response logging. It's designed to be used in microservice environments and provides a flexible and powerful way to log HTTP traffic.

This extension provides:

-   **Automatic HTTP Logging**: Automatically logs all incoming and outgoing HTTP requests and responses.
-   **Flexible Configuration**: A rich set of configuration options to customize logging behavior, including formatting, obfuscation, and filtering.
-   **CDI Integration**: Seamless integration with Quarkus's CDI container, allowing for easy customization and extension.

## Getting Started

To use this extension, add the following dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>io.quarkiverse.logbook</groupId>
    <artifactId>quarkus-logbook</artifactId>
    <version>${quarkus-logbook.version}</version>
</dependency>
```

### Configuration

The extension can be configured using standard Quarkus configuration properties in your `application.properties` file. Here are some of the most common options:

-   **Formatting**: Choose from different log formats, such as JSON, cURL, or HTTP.
-   **Obfuscation**: Obfuscate sensitive data in headers, parameters, paths, and JSON bodies.
-   **Filtering**: Include or exclude requests from logging based on their path and method.
-   **Strategy**: Control how and when requests and responses are logged.
-   **Log levels**: Entries are written at `TRACE` under the `org.zalando.logbook` logger category, so that category's level is what switches logging on.

For a full list of configuration properties, please refer to the [official documentation](https://docs.quarkiverse.io/quarkus-logbook/dev/index.html).

### Logging levels in a built application

An in-process `@QuarkusTest` application logs `TRACE` out of the box, a built one does not: there the logging framework filters every category below its minimum level before the entry reaches the Writer, and that minimum level is fixed at build time. Lower it and let the handlers accept `TRACE`:

```properties
# Build time: let the Logbook category minimum level down to TRACE
quarkus.log.category."org.zalando.logbook".min-level=TRACE

# Let the log handlers accept TRACE
quarkus.log.console.level=TRACE
quarkus.log.file.level=TRACE
```

See [ADR 0002](docs/adr/0002-trace-writer-and-app-owned-minimum-level.md) for why the extension cannot set these itself.

Native-image applications need no additional reflection configuration for Logbook's JSON body formatter; the extension registers its body wrapper for Jackson serialization. The built application must still configure its Logbook category and handlers to accept `TRACE` as shown above.

### Example Configuration

Here's an example of how you might configure Logbook in your `application.properties`:

```properties
# Use the JSON format for logs
quarkus.logbook.format.style=json

# Obfuscate the 'Authorization' and 'X-API-Key' headers
quarkus.logbook.obfuscate.headers=Authorization,X-API-Key

# Obfuscate the 'password' and 'credit_card_number' fields in JSON bodies
quarkus.logbook.obfuscate.json-body-fields=password,credit_card_number

# Exclude health checks from logging
quarkus.logbook.predicate.exclude.path=/q/health

# With a status-dependent strategy, the threshold lives under the strategy section
quarkus.logbook.strategy=status-at-least
quarkus.logbook.strategy.minimum-status=400
```

## Quarkus 3.40 maintenance line

The `3.40.x` branch is the independent Quarkus 3.40 maintenance line and supports Java 17. Check out that branch to build or backport a fix; its Maven configuration targets Quarkus 3.40 directly, without a profile shared with the Quarkus 4 primary line. GitHub Actions runs the full JVM and native build on the branch with Java 17. Only applicable bug and security fixes are backported; new features target the primary line.

```shell
git switch 3.40.x
./mvnw -B clean install -Dno-format
```

## Documentation

The full documentation for this extension can be found on the [Quarkiverse Docs website](https://docs.quarkiverse.io/quarkus-logbook/dev/index.html).

## Contributing

Contributions are welcome! If you find a bug or have a feature request, please open an issue. If you'd like to contribute code, please open a pull request.

## License

This project is licensed under the Apache License, Version 2.0. See the [LICENSE](LICENSE) file for details.
