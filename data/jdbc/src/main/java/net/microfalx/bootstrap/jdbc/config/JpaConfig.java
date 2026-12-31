package net.microfalx.bootstrap.jdbc.config;

import org.hibernate.boot.model.naming.PhysicalNamingStrategy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JpaConfig {

    @Bean
    @ConditionalOnMissingBean
    public PhysicalNamingStrategy physicalNamingStrategy() {
        return new SnakeCaseNamingStrategy();
    }
}
