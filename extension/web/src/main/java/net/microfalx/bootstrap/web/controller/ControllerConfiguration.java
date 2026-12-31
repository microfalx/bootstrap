package net.microfalx.bootstrap.web.controller;

import org.springframework.boot.autoconfigure.web.ErrorProperties;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.webmvc.error.DefaultErrorAttributes;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

@Configuration
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ControllerConfiguration {

    private final WebProperties webProperties;

    public ControllerConfiguration(WebProperties webProperties) {
        this.webProperties = webProperties;
    }

    @Bean
    public DefaultErrorAttributes errorAttributes() {
        return new DefaultErrorAttributes();
    }

    @Bean
    public ErrorProperties errorProperties() {
        ErrorProperties errorProperties = webProperties.getError();
        errorProperties.getWhitelabel().setEnabled(false);
        return errorProperties;
    }
}
