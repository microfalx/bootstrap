package net.microfalx.bootstrap.jdbc.config;

import org.hibernate.boot.model.naming.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SnakeCaseNamingStrategyTest {

    private final SnakeCaseNamingStrategy strategy = new SnakeCaseNamingStrategy();

    @Test
    void quoted() {
        Identifier identifier = strategy.toPhysicalColumnName(new Identifier("startedAt", true), null);
        assertEquals("started_at", identifier.getText());
        assertTrue(identifier.isQuoted());
    }

    @Test
    void unquoted() {
        Identifier identifier = strategy.toPhysicalColumnName(new Identifier("startedAt", false), null);
        assertEquals("started_at", identifier.getText());
        assertFalse(identifier.isQuoted());
    }

    @Test
    void alreadyConverted() {
        assertEquals("rest_result", strategy.toPhysicalTableName(new Identifier("rest_result", true), null).getText());
    }
}
