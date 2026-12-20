package net.microfalx.bootstrap.demo.health;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "bootstrap.demo.generator")
@Getter
@Setter
@ToString
public class GeneratorProperties {

    private boolean issueEnabled = true;
    private boolean loggerEnabled = true;
    private boolean memoryEnabled = true;
}
