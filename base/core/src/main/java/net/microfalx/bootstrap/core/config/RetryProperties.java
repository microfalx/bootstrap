package net.microfalx.bootstrap.core.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("bootstrap.retry")
@Getter
@Setter
@ToString
public class RetryProperties {

    /**
     * The maximum number of attempts, including the initial one.
     */
    private int maxAttempts = 3;

    /**
     * The default 'initialInterval' value - 100 milliseconds. Coupled with the default
     * 'multiplier' value this gives a useful initial spread of pauses for 1-5 retries.
     */
    private long initialInterval = 100;

    /**
     * The maximum value of the backoff period in milliseconds.
     */
    private long maxInterval = 30_000;

    /**
     * The value to add to the backoff period for each retry attempt.
     */
    private double multiplier = 2;

}
