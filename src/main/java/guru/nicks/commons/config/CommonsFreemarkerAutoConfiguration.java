package guru.nicks.commons.config;

import guru.nicks.commons.impl.FreemarkerTemplateServiceImpl;
import guru.nicks.commons.service.FreemarkerTemplateService;

import freemarker.core.TemplateClassResolver;
import freemarker.template.Configuration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * Creates the {@link FreemarkerTemplateService} bean on top of Spring Boot's autoconfigured
 * {@code freemarker.template.Configuration}, hardening the latter against Server-Side Template Injection (SSTI): the
 * {@code ?new} builtin may no longer instantiate the dangerous {@code ObjectConstructor} / {@code Execute} classes, and
 * the {@code api} builtin stays disabled.
 * <p>
 * WARNING: templates must never contain user-authored fragments - the hardening above is defense-in-depth, not a
 * substitute for keeping template content under developer control.
 */
@AutoConfiguration
@Slf4j
public class CommonsFreemarkerAutoConfiguration {

    /**
     * Creates {@link FreemarkerTemplateService} bean if it's not already present.
     */
    @ConditionalOnMissingBean(FreemarkerTemplateService.class)
    @Bean
    public FreemarkerTemplateService freemarkerTemplateService(Configuration configuration) {
        // defense-in-depth against SSTI: the default resolver in FreeMarker 2.3.x is UNRESTRICTED_RESOLVER, which
        // lets any template (even one with accidentally user-influenced content) instantiate arbitrary classes
        configuration.setNewBuiltinClassResolver(TemplateClassResolver.SAFER_RESOLVER);
        configuration.setAPIBuiltinEnabled(false);
        log.info("Hardened {} against SSTI: '?new' is restricted to safe classes, 'api' builtin is disabled",
                Configuration.class.getSimpleName());

        return new FreemarkerTemplateServiceImpl(configuration);
    }

}
