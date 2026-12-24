package net.microfalx.bootstrap.demo.health;

import net.microfalx.argus.api.Issue;

import java.util.List;
import java.util.function.Supplier;

import static net.microfalx.argus.api.Issue.Severity.*;
import static net.microfalx.argus.api.Issue.Type.*;
import static net.microfalx.bootstrap.demo.health.ScenarioUtils.*;

/**
 * A problem which could be reported by a module of a typical (online store) application.
 * <p>
 * The type, module and name identify an issue, so they are fixed and a scenario selected multiple times is tracked as
 * multiple occurrences of the same issue. Everything which changes between occurrences belongs to the description.
 *
 * @param type        the type of the issue
 * @param module      the application module which reports the issue
 * @param name        the name of the issue
 * @param severities  the severities which make sense for the issue, one is selected for each occurrence
 * @param description supplies a description for each occurrence
 */
record IssueScenario(Issue.Type type, String module, String name, List<Issue.Severity> severities,
                     Supplier<String> description) {

    static final List<IssueScenario> ALL = List.of(
            // Security
            of(SECURITY, "Authentication", "Repeated failed logins", List.of(MEDIUM, HIGH),
                    () -> "%d failed login attempts for user '%s' from %s in the last 5 minutes"
                            .formatted(between(10, 80), email(), ip())),
            of(SECURITY, "API Gateway", "Invalid token signature", List.of(HIGH, CRITICAL),
                    () -> "Rejected an access token with an invalid signature, client address %s, path %s"
                            .formatted(ip(), endpoint())),
            of(SECURITY, "User Management", "Unauthorized role change", List.of(HIGH, CRITICAL),
                    () -> "User '%s' attempted to grant the administrator role without having the required permission"
                            .formatted(email())),

            // Denial of Service
            of(DOS, "API Gateway", "Request rate limit exceeded", List.of(MEDIUM, HIGH),
                    () -> "Client %s sent %d requests/s to %s, the limit is 50 requests/s"
                            .formatted(ip(), between(120, 900), endpoint())),
            of(DOS, "Registration", "Automated account creation", List.of(MEDIUM, HIGH),
                    () -> "%d accounts requested from %s in the last minute, address blocked for 15 minutes"
                            .formatted(between(40, 300), ip())),

            // Performance
            of(PERFORMANCE, "Product Catalog", "Slow product search query", List.of(LOW, MEDIUM),
                    () -> "Query on table 'product' took %d ms and examined %d rows, no suitable index was found"
                            .formatted(between(2_000, 15_000), between(200_000, 3_000_000))),
            of(PERFORMANCE, "Reporting", "Excessive garbage collection", List.of(MEDIUM, HIGH),
                    () -> "Garbage collection used %d%% of the CPU time while generating the monthly sales report"
                            .formatted(between(20, 60))),

            // Availability
            of(AVAILABILITY, "Search", "Search cluster has no primary node", List.of(HIGH, CRITICAL),
                    () -> "No primary node was elected for %d seconds, search requests are rejected"
                            .formatted(between(15, 180))),
            of(AVAILABILITY, "Payments", "Payment service health check failed", List.of(CRITICAL),
                    () -> "%d consecutive health checks failed on %s, the instance was removed from the load balancer"
                            .formatted(between(3, 10), host("payments"))),

            // Connectivity
            of(CONNECTIVITY, "Database", "Primary database unreachable", List.of(HIGH, CRITICAL),
                    () -> "Connection to %s:3306 timed out after %d ms"
                            .formatted(host("mysql"), between(5_000, 30_000))),
            of(CONNECTIVITY, "Notifications", "Mail server connection refused", List.of(MEDIUM, HIGH),
                    () -> "Connection to %s:587 was refused, %d messages are waiting to be delivered"
                            .formatted(host("smtp"), between(5, 400))),
            of(CONNECTIVITY, "Shipping", "Carrier host name not resolved", List.of(MEDIUM),
                    () -> "DNS lookup for the carrier API failed on %s, shipping rates cannot be refreshed"
                            .formatted(host("shipping"))),

            // Stability
            of(STABILITY, "Orders", "Deadlock while updating stock", List.of(MEDIUM, HIGH),
                    () -> "Transaction for order #%d was rolled back after a deadlock on table 'stock_item'"
                            .formatted(orderId())),
            of(STABILITY, "Reporting", "Out of memory during export", List.of(HIGH, CRITICAL),
                    () -> "Export of %d rows failed on %s: Java heap space"
                            .formatted(between(500_000, 5_000_000), host("reporting"))),
            of(STABILITY, "Shopping Cart", "Unhandled exception at checkout", List.of(MEDIUM, HIGH),
                    () -> "NullPointerException while calculating the total for cart #%d, no shipping address"
                            .formatted(orderId())),

            // Configuration
            of(CONFIGURATION, "Payments", "Payment provider key about to expire", List.of(LOW, MEDIUM),
                    () -> "The API key used by the payment provider expires in %d days"
                            .formatted(between(2, 14))),
            of(CONFIGURATION, "Database", "Connection pool larger than server limit", List.of(MEDIUM),
                    () -> "The pool on %s allows %d connections, but the database server accepts only 150"
                            .formatted(host("orders"), between(160, 400))),

            // Observability
            of(OBSERVABILITY, "Monitoring", "Metrics not received", List.of(LOW, MEDIUM),
                    () -> "No metrics were received from %s in the last %d minutes"
                            .formatted(host("orders"), between(5, 45))),
            of(OBSERVABILITY, "Monitoring", "Trace spans dropped", List.of(NOTICE, LOW),
                    () -> "The trace exporter queue is full, %d spans were dropped"
                            .formatted(between(100, 8_000))),

            // Data Integrity
            of(DATA_INTEGRITY, "Product Import", "Invalid supplier file", List.of(LOW, MEDIUM),
                    () -> "Failed to parse 'supplier_%d.csv' at line %d: expected 12 columns, found %d"
                            .formatted(between(100, 999), between(2, 20_000), between(3, 11))),
            of(DATA_INTEGRITY, "Billing", "Duplicate invoice number", List.of(HIGH),
                    () -> "Invoice INV-%d is already assigned to another order, order #%d was not invoiced"
                            .formatted(between(100_000, 999_999), orderId())),
            of(DATA_INTEGRITY, "Inventory", "Negative stock level", List.of(MEDIUM, HIGH),
                    () -> "Product SKU-%d has a stock level of -%d after reconciliation"
                            .formatted(between(10_000, 99_999), between(1, 25))),

            // Reliability
            of(RELIABILITY, "Scheduler", "Nightly job fails intermittently", List.of(MEDIUM),
                    () -> "Job 'price-synchronization' failed %d times in the last 10 runs"
                            .formatted(between(2, 6))),
            of(RELIABILITY, "Notifications", "Webhook delivery is flaky", List.of(LOW, MEDIUM),
                    () -> "%d%% of the order status webhooks needed more than one delivery attempt in the last hour"
                            .formatted(between(10, 45))),

            // Capacity
            of(CAPACITY, "Database", "Connection pool almost exhausted", List.of(MEDIUM, HIGH),
                    () -> "%d of 100 connections are in use on %s, %d threads are waiting for a connection"
                            .formatted(between(90, 100), host("orders"), between(1, 40))),
            of(CAPACITY, "Document Storage", "Low disk space", List.of(MEDIUM, HIGH, CRITICAL),
                    () -> "Volume /data on %s is %d%% full"
                            .formatted(host("storage"), between(85, 99))),

            // Dependency
            of(DEPENDENCY, "Payments", "Payment provider returns errors", List.of(HIGH, CRITICAL),
                    () -> "The payment provider answered with HTTP 503 to %d%% of the requests in the last 5 minutes"
                            .formatted(between(10, 70))),
            of(DEPENDENCY, "Shipping", "Carrier API is throttling requests", List.of(LOW, MEDIUM),
                    () -> "The carrier API answered with HTTP 429, next attempt in %d seconds"
                            .formatted(between(30, 300))),

            // Resilience
            of(RESILIENCE, "Recommendations", "Circuit breaker open", List.of(MEDIUM, HIGH),
                    () -> "Circuit breaker opened at a failure rate of %d%%, best sellers are displayed instead"
                            .formatted(between(50, 95))),
            of(RESILIENCE, "Billing", "Retries exhausted", List.of(MEDIUM, HIGH),
                    () -> "Invoice for order #%d was moved to the dead letter queue after 5 attempts"
                            .formatted(orderId())),

            // Latency
            of(LATENCY, "Shopping Cart", "Checkout latency above objective", List.of(MEDIUM, HIGH),
                    () -> "The 95th percentile was %d ms over the last 15 minutes, the objective is 800 ms"
                            .formatted(between(900, 4_000))),
            of(LATENCY, "API Gateway", "Slow endpoint", List.of(LOW, MEDIUM),
                    () -> "Average response time for %s was %d ms over the last 15 minutes, the objective is 300 ms"
                            .formatted(endpoint(), between(350, 2_500))),

            // Throughput
            of(THROUGHPUT, "Orders", "Order queue backlog is growing", List.of(MEDIUM, HIGH),
                    () -> "%d orders are waiting to be processed, the oldest was received %d minutes ago"
                            .formatted(between(500, 20_000), between(5, 90))),
            of(THROUGHPUT, "Search", "Indexing rate dropped", List.of(LOW, MEDIUM),
                    () -> "%d documents/s are indexed, the usual rate is 1500 documents/s"
                            .formatted(between(50, 700)))
    );

    /**
     * Creates an occurrence of this scenario.
     *
     * @return a non-null instance
     */
    Issue createIssue() {
        return Issue.create(type, name).withModule(module).withSeverity(oneOf(severities))
                .withDescription(description.get());
    }

    private static IssueScenario of(Issue.Type type, String module, String name, List<Issue.Severity> severities,
                                    Supplier<String> description) {
        return new IssueScenario(type, module, name, severities, description);
    }
}
