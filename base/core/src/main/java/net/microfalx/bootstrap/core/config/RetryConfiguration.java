package net.microfalx.bootstrap.core.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.resilience.annotation.EnableResilientMethods;

import java.time.Duration;

@EnableResilientMethods
@Configuration
public class RetryConfiguration {

    @Autowired(required = false) private RetryProperties properties = new RetryProperties();

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    @ConditionalOnMissingBean(RetryTemplate.class)
    public RetryTemplate retryTemplate() {
        RetryPolicy retryPolicy = RetryPolicy.builder()
                .maxRetries(Math.max(0, properties.getMaxAttempts() - 1))
                .delay(Duration.ofMillis(properties.getInitialInterval()))
                .jitter(Duration.ofMillis(properties.getInitialInterval() / 2))
                .multiplier(properties.getMultiplier())
                .maxDelay(Duration.ofMillis(properties.getMaxInterval()))
                .timeout(Duration.ofMillis(properties.getMaxInterval()))
                .build();
        return new RetryTemplate(retryPolicy);
    }
}
