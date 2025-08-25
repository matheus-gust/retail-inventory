package com.mssys.retail.command.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.validation.Validator; // <-- SPRING
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.Locale;

@Configuration
public class I18nConfig implements WebMvcConfigurer {

    @Bean
    public MessageSource messageSource() {
        var ms = new ReloadableResourceBundleMessageSource();
        ms.setBasenames("classpath:i18n/ValidationMessages");
        ms.setDefaultEncoding("UTF-8");
        ms.setFallbackToSystemLocale(false);
        ms.setUseCodeAsDefaultMessage(true);
        return ms;
    }

    @Bean
    public LocalValidatorFactoryBean validatorFactoryBean(MessageSource ms) {
        var bean = new LocalValidatorFactoryBean();
        bean.setValidationMessageSource(ms);
        return bean;
    }

    @Override
    public Validator getValidator() {
        return validatorFactoryBean(messageSource());
    }

    @Bean
    public LocaleResolver localeResolver() {
        var r = new AcceptHeaderLocaleResolver();
        r.setDefaultLocale(Locale.forLanguageTag("pt-BR"));
        return r;
    }
}
