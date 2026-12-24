package net.microfalx.bootstrap.demo.health;

import net.datafaker.Faker;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Creates the random values used by scenarios to describe an occurrence.
 */
final class ScenarioUtils {

    private static final Faker FAKER = new Faker();

    private ScenarioUtils() {
    }

    static int between(int minimum, int maximum) {
        return ThreadLocalRandom.current().nextInt(minimum, maximum + 1);
    }

    static <T> T oneOf(List<T> values) {
        return values.get(ThreadLocalRandom.current().nextInt(values.size()));
    }

    static int orderId() {
        return between(100_000, 999_999);
    }

    static String host(String service) {
        return "%s-%02d.internal".formatted(service, between(1, 4));
    }

    static String endpoint() {
        return oneOf(List.of("/api/products", "/api/cart", "/api/orders", "/api/customers", "/api/search"));
    }

    static String email() {
        return FAKER.internet().safeEmailAddress();
    }

    static String ip() {
        return FAKER.internet().ipV4Address();
    }
}
