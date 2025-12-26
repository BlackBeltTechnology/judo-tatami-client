# JUDO Tatami Client Workflow Maven Plugin

This plugin manages and executes generators for JUDO frontend.

It generates UI and Flutter Client code from ESM model. Currently Flutter frontend is generated only, it will be extended in the future.

## Documentation

For detailed documentation, please check the corresponding documentation repository:

[judo-tatami-client-workflow-maven-plugin-docs](../judo-tatami-client-workflow-maven-plugin-docs)

## Usage

Add the plugin to your project's `pom.xml`:

```xml
<plugin>
    <groupId>hu.blackbelt.judo.tatami</groupId>
    <artifactId>judo-tatami-client-workflow-maven-plugin</artifactId>
    <version>${judo-tatami-client-version}</version>
    <executions>
        <execution>
            <goals>
                <goal>generate</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

## Build

```bash
mvn clean install
```

## License

This program and the accompanying materials are made available under the terms of the Eclipse Public License 2.0 which is available at http://www.eclipse.org/legal/epl-2.0.
