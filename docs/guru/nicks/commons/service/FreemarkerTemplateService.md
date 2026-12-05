# FreemarkerTemplateService

`guru.nicks.commons.service.FreemarkerTemplateService` — module `freemarker-starter`.

Renders Freemarker templates to strings. Inject this interface (the
[auto-configuration](../config/CommonsFreemarkerAutoConfiguration.md) provides the bean) whenever an email body,
notification text or any other text needs to be produced from a `.ftl` template plus a data model.

## Overview

- Single method: `render(String templateName, Map<?, ?> templateContext)` returns the rendered template as a string.
- The data model may mix types freely: strings, numbers, booleans, lists, nested maps or plain objects.
- Template lookup delegates to the injected `freemarker.template.Configuration` (Spring Boot default:
  `classpath:/templates/`).
- Unreadable templates and rendering failures surface as `IllegalArgumentException` with the original cause attached.

## Quick Start

```java
import guru.nicks.commons.service.FreemarkerTemplateService;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class EmailBodyBuilder {

    private final FreemarkerTemplateService templateService;

    public EmailBodyBuilder(FreemarkerTemplateService templateService) {
        this.templateService = templateService;
    }

    public String buildWelcomeBody(String username) {
        return templateService.render("emails/welcome.ftl", Map.of("username", username));
    }
}
```

With `src/main/resources/templates/emails/welcome.ftl` containing `Hello, ${username}!`, the result is
`Hello, Alice!`.

## Examples

### Rendering with a nested model

The context map is passed to Freemarker as is — nested maps, lists and objects are accessible from the template with
the usual `${...}` and `<#list>` syntax.

```java
import guru.nicks.commons.service.FreemarkerTemplateService;

import java.util.List;
import java.util.Map;

String html = templateService.render("emails/order.ftl", Map.of(
        "user", Map.of("name", "John", "age", 30, "email", "john@example.com"),
        "items", List.of("apple", "banana", "cherry")));
```

Template:

```freemarker
User: ${user.name}, Age: ${user.age}, Email: ${user.email}
Items: <#list items as item>${item}<#sep>, </#sep></#list>
```

### Conditional logic

Standard Freemarker directives work as expected:

```freemarker
<#if active>Active<#else>Inactive</#if>
```

```java
String status = templateService.render("status.ftl", Map.of("active", true));
// -> "Active"
```

### Error handling

Both failure modes throw `IllegalArgumentException`; the message and cause carry the Freemarker details.

```java
import guru.nicks.commons.service.FreemarkerTemplateService;

import java.util.Map;

// template does not exist on the classpath
try {
    templateService.render("no-such-template.ftl", Map.of());
} catch (IllegalArgumentException e) {
    // message starts with 'Template unreadable: ...'
}

// template exists but references a missing variable -> 'Failed to render template: ...'
templateService.render("missing-var.ftl", Map.of());
```

## Notes

- **Argument types:** `templateContext` is `Map<?, ?>`, so any map works; keys are template variable names.
- **Template resolution:** template names are resolved by the injected `freemarker.template.Configuration` — with
  Spring Boot defaults, `hello.ftl` means `classpath:/templates/hello.ftl` (configurable via `spring.freemarker.*`).
- **Exceptions:** an unreadable template throws `IllegalArgumentException` (`Template unreadable: ...`); template
  syntax errors or missing variables throw `IllegalArgumentException` (`Failed to render template: ...`), both with
  the original Freemarker exception as cause.

## See Also

- [FreemarkerTemplateServiceImpl](../impl/FreemarkerTemplateServiceImpl.md) — the default implementation
- [CommonsFreemarkerAutoConfiguration](../config/CommonsFreemarkerAutoConfiguration.md) — how the bean is registered
- [Module README](../../../../../README.md)
- Cucumber tests: [FreemarkerTemplateRenderer.feature](../../../../../src/test/resources/cucumber/FreemarkerTemplateRenderer.feature)
