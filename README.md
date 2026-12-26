# Quarkus Logbook

[![Version](https://img.shields.io/maven-central/v/io.quarkiverse.logbook/quarkus-logbook?logo=apache-maven&style=flat-square)](https://central.sonatype.com/artifact/io.quarkiverse.logbook/quarkus-logbook-parent)

## Introduction

This extension integrates [Zalando Logbook](https://github.com/zalando/logbook) with [Quarkus](https://quarkus.io/). Logbook is an extensible Java library for HTTP request and response logging. It's designed to be used in microservice environments and provides a flexible and powerful way to log HTTP traffic.

This extension provides:

-   **Automatic HTTP Logging**: Automatically logs all incoming and outgoing HTTP requests and responses.
-   **Flexible Configuration**: A rich set of configuration options to customize logging behavior, including formatting, obfuscation, and filtering.
-   **CDI Integration**: Seamless integration with Quarkus's CDI container, allowing for easy customization and extension.

## Releases

Releases are published to [GitHub Packages](https://github.com/Saphri/quarkus-logbook/packages) and [GitHub Releases](https://github.com/Saphri/quarkus-logbook/releases). GitHub Packages requires authentication even for public packages.

| Release line | Branch | Version | Quarkus | Java |
|---|---|---|---|---|
| 2.x | `main` | `2.x.y` (first release `2.0.0`) | 4.0.2.1 | 21 or newer |
| 1.0.x | `3.40.x` | `1.0.z` (first release `1.0.0`) | 3.40.x | 17 or newer |

### Consuming from GitHub Packages

Add the repository to the consuming project's `pom.xml`:

```xml
<repositories>
  <repository>
    <id>github</id>
    <url>https://maven.pkg.github.com/Saphri/quarkus-logbook</url>
  </repository>
</repositories>

<dependency>
  <groupId>io.quarkiverse.logbook</groupId>
  <artifactId>quarkus-logbook</artifactId>
  <version>1.0.0</version>
</dependency>
```

Authenticate in `~/.m2/settings.xml` with a GitHub token that has the `read:packages` scope:

```xml
<settings>
  <servers>
    <server>
      <id>github</id>
      <username>YOUR_GITHUB_USERNAME</username>
      <password>${env.GITHUB_PACKAGES_TOKEN}</password>
      <repositoryOrigins>
        <repositoryOrigin>https://maven.pkg.github.com</repositoryOrigin>
      </repositoryOrigins>
    </server>
  </servers>
</settings>
```

### Publishing a release

Release from `main` or `3.40.x` with the `Release` workflow, either from Actions or the GitHub CLI:

```shell
gh workflow run release.yml --ref main -f version=2.0.0 -f dry_run=true
gh workflow run release.yml --ref 3.40.x -f version=1.0.0 -f dry_run=true
```

`dry_run` defaults to `true`. A dry run validates the version, waits for the latest `Build` run for the branch commit to succeed, builds and tests the versioned source, and publishes nothing. Set `dry_run=false` to publish the parent and extension modules to GitHub Packages, push the `vX.Y.Z` tag, and create the GitHub Release. Release commits exist only on the tag; `main` and `3.40.x` stay at `999-SNAPSHOT`.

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

## Documentation

The full documentation for this extension can be found on the [Quarkiverse Docs website](https://docs.quarkiverse.io/quarkus-logbook/dev/index.html).

## Contributing

Contributions are welcome! If you find a bug or have a feature request, please open an issue. If you'd like to contribute code, please open a pull request.

## License

This project is licensed under the Apache License, Version 2.0. See the [LICENSE](LICENSE) file for details.
