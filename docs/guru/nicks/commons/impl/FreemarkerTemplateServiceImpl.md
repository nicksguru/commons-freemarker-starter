# FreemarkerTemplateServiceImpl

`guru.nicks.commons.impl.FreemarkerTemplateServiceImpl` — module `freemarker-starter`.

Default implementation of [FreemarkerTemplateService](../service/FreemarkerTemplateService.md). Application code
should inject the interface — this page matters when you want to understand the bean wiring or construct the
implementation yourself (e.g. in tests or when replacing the auto-configured bean).

## Overview

- Single constructor argument: a `freemarker.template.Configuration` (Lombok `@RequiredArgsConstructor`).
- `render(...)` loads the template via `configuration.getTemplate(templateName)`, then processes it with Spring's
  `FreeMarkerTemplateUtils.processTemplateIntoString(...)`.
- IO failures while loading, and template processing failures, are rethrown as `IllegalArgumentException` with the
  original exception as cause.
- Registered automatically by
  [CommonsFreemarkerAutoConfiguration](../config/CommonsFreemarkerAutoConfiguration.md) unless you define your own
  `FreemarkerTemplateService` bean.

## Quick Start

In a Spring Boot application you normally never touch this class — the starter wires it:

```java
import guru.nicks.commons.service.FreemarkerTemplateService;

import org.springframework.beans.factory.annotation.Autowired;

public class AnyService {

    @Autowired
    private FreemarkerTemplateService templateService; // actually a FreemarkerTemplateServiceImpl
}
```

## Examples

### Manual construction (tests, non-boot contexts)

Pass any `freemarker.template.Configuration`; here it is pointed at a custom template directory:

```java
import guru.nicks.commons.impl.FreemarkerTemplateServiceImpl;
import guru.nicks.commons.service.FreemarkerTemplateService;

import freemarker.template.Configuration;

import java.util.Map;

Configuration configuration = new Configuration(Configuration.VERSION_2_3_31);
configuration.setDirectoryForTemplateLoading(new java.io.File("src/main/resources/templates"));

FreemarkerTemplateService templateService = new FreemarkerTemplateServiceImpl(configuration);

String output = templateService.render("hello.ftl", Map.of("name", "Alice"));
```

### Overriding the auto-configured bean

The auto-configuration uses `@ConditionalOnMissingBean`, so registering your own bean replaces the default:

```java
import guru.nicks.commons.service.FreemarkerTemplateService;

import freemarker.template.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TemplateConfig {

    @Bean
    public FreemarkerTemplateService freemarkerTemplateService(Configuration configuration) {
        return new guru.nicks.commons.impl.FreemarkerTemplateServiceImpl(configuration);
    }
}
```

## Notes

- **No state:** the impl holds only the injected `Configuration`; all rendering state lives in Freemarker.
- **Exception wrapping:** `configuration.getTemplate(...)` IO failures become `IllegalArgumentException`
  (`Template unreadable: ...`); `TemplateException` during processing becomes `IllegalArgumentException`
  (`Failed to render template: ...`).

## See Also

- [FreemarkerTemplateService](../service/FreemarkerTemplateService.md) — the interface to inject, with usage examples
- [CommonsFreemarkerAutoConfiguration](../config/CommonsFreemarkerAutoConfiguration.md) — bean registration
- [Module README](../../../../../README.md)
- Cucumber tests: [FreemarkerTemplateRenderer.feature](../../../../../src/test/resources/cucumber/FreemarkerTemplateRenderer.feature)
