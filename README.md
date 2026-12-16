# GWT Plugin for IntelliJ IDEA

[![JetBrains IntelliJ IDEA Plugin](https://img.shields.io/badge/IntelliJ%20IDEA-GWT%20Plugin-blue)](https://plugins.jetbrains.com/plugin/14590-gwt)
[![GitHub Actions](https://github.com/Vertispan/gwt-intellij-plugin/actions/workflows/build.yml/badge.svg)](https://github.com/Vertispan/gwt-intellij-plugin/actions/workflows/build.yml)

This plugin provides comprehensive support for Google Web Toolkit (GWT) development in IntelliJ IDEA. It offers coding
assistance for GWT projects including code completion, syntax highlighting, error detection with quick fixes,
refactorings, and much more.

## Features

- **Code Intelligence**: Advanced code completion, syntax highlighting, and error detection specific to GWT
- **UiBinder Support**: Full support for UiBinder XML files with schema validation and code assistance
- **JSNI Integration**: Native JavaScript injection support with references and completion
- **RPC Development**: Support for GWT RPC async services with code generation
- **ClientBundle/CSS**: ClientBundle and CSS resource support with GWT dialect
- **i18n**: Internationalization support for Constants and Messages
- **Run Configurations**: Dedicated run configurations for development and production modes
- **Compilation Integration**: Seamless integration with GWT compiler
- **Build System Support**: Integration with Maven and Gradle build systems
- **Refactorings**: GWT-specific refactorings and code generation

## Installation

### From JetBrains Marketplace

1. Open IntelliJ IDEA
2. Go to **File** → **Plugins**
3. Search for "GWT" in the Marketplace tab
4. Click **Install** and restart IntelliJ IDEA

### From Source

1. Clone this repository
2. Build with Gradle:
   ```bash
   ./gradlew buildPlugin
   ```
3. Install the generated plugin zip from `build/distributions` via **File** → **Plugins** → **Install Plugin from Disk**

## System Requirements

- IntelliJ IDEA 2026.3 or later (Community or Ultimate)
- Java 25 or later
- GWT SDK 2.8 or later

## Contributing

Before submitting a pull request, please [open an issue](https://github.com/Vertispan/gwt-intellij-plugin/issues) to
discuss your proposed changes. This allows the maintainers to provide feedback and ensure the change aligns with the
project's direction.

### Building and Testing

The project is built with Gradle, and can be built with the Gradle wrapper included in the repository.

To run tests, run:

```bash
./gradlew check
```

These should be passing for any pull request.

At present, checks do not include the `verifyPlugin` task, as the plugin uses many internal/experimental APIs. This is
[tracked in issue #235](https://github.com/Vertispan/gwt-intellij-plugin/issues/235).

### Development

The plugin uses a two-process architecture:
- IDE side (`com.intellij.gwt.*`) handles configuration, code-insight, UI, and launching
- External JPS build process (`org.jetbrains.jps.gwt.*`) runs `com.google.gwt.dev.Compiler` out-of-process

### Testing

- Unit tests are located in the `test/` directory
- Integration tests use test fixtures in `testData/`
- The test-quarantined directory contains tests that require additional JetBrains test frameworks

## License

This repository and all of its contents are licensed under the Apache 2.0 license. See [LICENSE](LICENSE) for details.

## Acknowledgements

This repository was migrated with permission from the [JetBrains obsolete plugin repo](https://github.com/JetBrains/intellij-obsolete-plugins),
and is now [deployed to the JetBrains Marketplace](https://plugins.jetbrains.com/plugin/14590-gwt) at the same location
as when under development by JetBrains, though is now compatible with Community edition.

## Support

For issues and feature requests, please open an issue on the [GitHub repository](https://github.com/Vertispan/gwt-intellij-plugin/issues).
