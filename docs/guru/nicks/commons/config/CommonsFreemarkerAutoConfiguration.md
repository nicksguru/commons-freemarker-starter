# CommonsFreemarkerAutoConfiguration

`guru.nicks.commons.config.CommonsFreemarkerAutoConfiguration` — module `freemarker-starter`.

Spring Boot auto-configuration for Freemarker template rendering. It registers a
`guru.nicks.commons.service.FreemarkerTemplateService` bean on top of the `freemarker.template.Configuration` bean
that Spring Boot's own Freemarker support creates — add the starter, put templates on the classpath, inject the
service.

## Overview

- Registers a `FreemarkerTemplateService` bean (backed by
  [FreemarkerTemplateServiceImpl](../impl/FreemarkerTemplateServiceImpl.md)) unless the application already defines
  one (`@ConditionalOnMissingBean`).
- The service is built around the standard `freemarker.template.Configuration` bean, so template location, encoding
  and other settings follow the usual `spring.freemarker.*` properties.
- Registers no beans and properties of its own beyond the service.

## Quick Start

Add the dependency (version managed by the `bom`):

```xml
<dependency>
    <groupId>guru.nicks.commons</groupId>
    <artifactId>freemarker-starter</artifactId>
</dependency>
```

Put a template under `src/main/resources/templates/` (Spring Boot's default template loader path):

```freemarker
<!-- src/main/resources/templates/hello.ftl -->
Hello, ${name}!
```

Inject and render:

```java
import guru.nicks.commons.service.FreemarkerTemplateService;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class Greeter {

    private final FreemarkerTemplateService templateService;

    public Greeter(FreemarkerTemplateService templateService) {
        this.templateService = templateService;
    }

    public String greet(String name) {
        return templateService.render("hello.ftl", Map.of("name", name));
    }
}
```

## Examples

### Customizing the Freemarker configuration

Template discovery and rendering behavior come from Spring Boot's Freemarker auto-configuration — tune them with the
standard `spring.freemarker.*` properties:

```yaml
spring:
  freemarker:
    prefix:          # empty prefix: template names like 'hello.ftl' resolve under classpath:/templates/
    suffix: .ftl
    check-template-location: true
```

### Replacing the service bean

The auto-configuration backs off when a `FreemarkerTemplateService` bean already exists, so a custom implementation
simply needs to be registered:

```java
import guru.nicks.commons.impl.FreemarkerTemplateServiceImpl;
import guru.nicks.commons.service.FreemarkerTemplateService;

import freemarker.template.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CustomTemplateConfig {

    @Bean
    public FreemarkerTemplateService freemarkerTemplateService(Configuration configuration) {
        return new FreemarkerTemplateServiceImpl(configuration); // or your own implementation
    }
}
```

## Notes

- The class is annotated `@AutoConfiguration` and listed in
  `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`, so it is picked up by Spring
  Boot automatically — never instantiate it manually.
- The `freemarker.template.Configuration` bean consumed here is produced by Spring Boot's Freemarker support
  (`spring-boot-starter-freemarker`, which this starter depends on), not by this module.

## See Also

- [FreemarkerTemplateService](../service/FreemarkerTemplateService.md) — the interface your code should inject
- [FreemarkerTemplateServiceImpl](../impl/FreemarkerTemplateServiceImpl.md) — the registered implementation
- [Module README](../../../../../README.md)
- Cucumber tests: [FreemarkerTemplateRenderer.feature](../../../../../src/test/resources/cucumber/FreemarkerTemplateRenderer.feature)
