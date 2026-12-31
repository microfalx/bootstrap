package net.microfalx.bootstrap.jdbc.config;

import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategySnakeCaseImpl;

/**
 * A naming strategy which converts all names to snake case, including the quoted ones.
 * <p>
 * The default strategy leaves quoted names unchanged, which means names are never converted when
 * <code>hibernate.globally_quoted_identifiers</code> is enabled.
 */
public class SnakeCaseNamingStrategy extends PhysicalNamingStrategySnakeCaseImpl {

    @Override
    protected Identifier quotedIdentifier(Identifier name) {
        return new Identifier(unquotedIdentifier(name).getText(), true);
    }
}
