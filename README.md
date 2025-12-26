# judo-tatami-client

[![Build](https://github.com/BlackBeltTechnology/judo-tatami-client/actions/workflows/build.yml/badge.svg?branch=develop)](https://github.com/BlackBeltTechnology/judo-tatami-client/actions/workflows/build.yml)

JUDO Tatami client project contains the transformation and client templates for frontend generation.

## Documentation

For usage in project check [judo-tatami-client-workflow-maven plugin documentation](judo-tatami-client-workflow-maven-plugin/README.md) for more information.

## Build Commands

### Shortcut to run the build for internal testing

> Without tests, or any checks!

```bash
mvn clean install -DskipTests -DskipFrontendGeneration -DskipFrontendCompile
```

### Run Tests

```bash
mvn clean test
```

### Run Full Build

```bash
mvn clean install
```

## Project Structure

See [AGENTS.md](AGENTS.md) for detailed information about the project structure and modules.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for contribution guidelines.

## License

This program and the accompanying materials are made available under the terms of the Eclipse Public License 2.0 which is available at http://www.eclipse.org/legal/epl-2.0.
