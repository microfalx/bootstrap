package net.microfalx.bootstrap.demo.health;

import net.datafaker.Faker;
import net.microfalx.metrics.Metrics;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public abstract class AbstractGenerator {

    protected static final Metrics METRICS = Metrics.of("Demo Generator");
    protected static final Faker faker = new Faker();
    protected static final Random random = ThreadLocalRandom.current();

}