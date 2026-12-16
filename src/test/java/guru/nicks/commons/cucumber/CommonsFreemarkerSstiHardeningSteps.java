package guru.nicks.commons.cucumber;

import guru.nicks.commons.config.CommonsFreemarkerAutoConfiguration;
import guru.nicks.commons.cucumber.world.TextWorld;
import guru.nicks.commons.service.FreemarkerTemplateService;

import freemarker.cache.StringTemplateLoader;
import freemarker.template.Configuration;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Step definitions for testing the SSTI hardening applied by {@link CommonsFreemarkerAutoConfiguration} to the shared
 * FreeMarker {@link Configuration}. Step patterns are prefixed with 'SSTI-hardened' to avoid duplicates with
 * {@link FreemarkerTemplateServiceSteps} (a real, not mocked, configuration is used here).
 */
@RequiredArgsConstructor
public class CommonsFreemarkerSstiHardeningSteps {

    // DI
    private final TextWorld textWorld;

    private FreemarkerTemplateService hardenedService;
    private String renderedOutput;

    @Given("an SSTI-hardened FreeMarker configuration with in-memory templates")
    public void givenHardenedConfiguration() {
        var configuration = new Configuration(Configuration.VERSION_2_3_31);
        var templateLoader = new StringTemplateLoader();
        templateLoader.putTemplate("safe.ftl", "Hello, ${name}!");
        templateLoader.putTemplate("attack.ftl",
                "<#assign objConstructor = \"freemarker.template.utility.ObjectConstructor\"?new()>");
        templateLoader.putTemplate("api.ftl", "${\"abc\"?api.length}");
        configuration.setTemplateLoader(templateLoader);

        hardenedService = new CommonsFreemarkerAutoConfiguration().freemarkerTemplateService(configuration);
    }

    @When("template {string} is rendered through the hardened configuration")
    public void whenTemplateIsRendered(String templateName) {
        var throwable = catchThrowable(() ->
                renderedOutput = hardenedService.render(templateName, Map.of("name", "World")));
        textWorld.setLastException(throwable);
    }

    @Then("the hardened rendering result should be {string}")
    public void thenRenderedResultShouldBe(String expected) {
        assertThat(textWorld.getLastException())
                .as("lastException")
                .isNull();
        assertThat(renderedOutput)
                .as("renderedOutput")
                .isEqualTo(expected);
    }

}
