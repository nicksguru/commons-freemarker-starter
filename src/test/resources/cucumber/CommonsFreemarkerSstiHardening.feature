Feature: CommonsFreemarkerAutoConfiguration SSTI hardening
  The auto-configuration should harden the shared FreeMarker configuration against Server-Side Template Injection:
  '?new' may no longer instantiate the dangerous ObjectConstructor class and the 'api' builtin stays disabled,
  while safe templates keep rendering

  Scenario: Safe template renders through the hardened configuration
    Given an SSTI-hardened FreeMarker configuration with in-memory templates
    When template "safe.ftl" is rendered through the hardened configuration
    Then no exception should be thrown
    And the hardened rendering result should be "Hello, World!"

  Scenario: ObjectConstructor instantiation via '?new' is rejected
    Given an SSTI-hardened FreeMarker configuration with in-memory templates
    When template "attack.ftl" is rendered through the hardened configuration
    Then IllegalArgumentException should be thrown
    And the exception message should contain "Failed to render template"

  Scenario: 'api' builtin is disabled
    Given an SSTI-hardened FreeMarker configuration with in-memory templates
    When template "api.ftl" is rendered through the hardened configuration
    Then IllegalArgumentException should be thrown
