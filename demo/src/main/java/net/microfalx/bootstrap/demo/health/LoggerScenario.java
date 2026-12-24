package net.microfalx.bootstrap.demo.health;

import com.mysql.cj.jdbc.exceptions.MySQLTransactionRollbackException;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mail.MailSendException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.client.ResourceAccessException;

import javax.net.ssl.SSLHandshakeException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.file.AccessDeniedException;
import java.nio.file.NoSuchFileException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.SQLTransientConnectionException;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static net.microfalx.bootstrap.demo.health.ScenarioUtils.between;
import static net.microfalx.bootstrap.demo.health.ScenarioUtils.oneOf;
import static org.slf4j.event.Level.ERROR;
import static org.slf4j.event.Level.WARN;

/**
 * A warning or an error which could be logged by a module of a typical (online store) application.
 * <p>
 * Events are grouped by exception class and stack trace or, without an exception, by the message pattern. For this
 * reason the message is a fixed pattern and the stack traces are fixed too. The application classes used as loggers and
 * in stack traces do not exist.
 *
 * @param level     the level of the event
 * @param location  the application code which logs the event, as {@code package.Class.method:line}
 * @param caller    the frames which lead to the application code
 * @param message   the message pattern, its only placeholder is replaced with the subject
 * @param subject   supplies what the event is about (an order, a file, a host, etc)
 * @param exception creates the exception for a subject, returns {@code null} if the event has no exception
 */
record LoggerScenario(Level level, String location, List<String> caller, String message, Supplier<Object> subject,
                      Function<Object, Throwable> exception) {

    private static final String BASE_PACKAGE = "net.microfalx.bootstrap.demo.store.";
    private static final String HIBERNATE_DIALECT = "org.springframework.orm.jpa.vendor.HibernateJpaDialect";

    /**
     * The frames of a web request.
     */
    private static final List<String> REQUEST = List.of(
            "org.springframework.web.method.support.InvocableHandlerMethod.doInvoke:258",
            "org.springframework.web.method.support.InvocableHandlerMethod.invokeForRequest:191",
            "org.springframework.web.servlet.DispatcherServlet.doDispatch:1089",
            "org.springframework.web.servlet.DispatcherServlet.doService:979",
            "org.springframework.web.servlet.FrameworkServlet.service:903",
            "jakarta.servlet.http.HttpServlet.service:658",
            "org.apache.catalina.core.ApplicationFilterChain.doFilter:138",
            "org.apache.catalina.core.StandardWrapperValve.invoke:165",
            "org.apache.coyote.http11.Http11Processor.service:397",
            "org.apache.tomcat.util.net.NioEndpoint$SocketProcessor.doRun:1776",
            "java.lang.Thread.run:1583");

    /**
     * The frames of a scheduled job.
     */
    private static final List<String> JOB = List.of(
            "org.springframework.scheduling.support.ScheduledMethodRunnable.run:130",
            "org.springframework.scheduling.support.DelegatingErrorHandlingRunnable.run:54",
            "java.util.concurrent.Executors$RunnableAdapter.call:572",
            "java.util.concurrent.FutureTask.runAndReset:358",
            "java.util.concurrent.ScheduledThreadPoolExecutor$ScheduledFutureTask.run:305",
            "java.util.concurrent.ThreadPoolExecutor.runWorker:1144",
            "java.util.concurrent.ThreadPoolExecutor$Worker.run:642",
            "java.lang.Thread.run:1583");

    static final List<LoggerScenario> ALL = List.of(
            // Database
            of(ERROR, "order.OrderService.placeOrder:142", REQUEST, "Failed to place order #{}",
                    ScenarioUtils::orderId,
                    id -> at(new CannotAcquireLockException("could not execute statement [Deadlock found when "
                                    + "trying to get lock; try restarting transaction] "
                                    + "[update stock_item set quantity=? where id=?]",
                                    at(new MySQLTransactionRollbackException("Deadlock found when trying to get lock; "
                                                    + "try restarting transaction", "40001", 1213),
                                            "com.mysql.cj.jdbc.exceptions.SQLError.createSQLException:115",
                                            "com.mysql.cj.jdbc.ClientPreparedStatement.executeUpdate:989",
                                            "com.zaxxer.hikari.pool.ProxyPreparedStatement.executeUpdate:61")),
                            HIBERNATE_DIALECT + ".convertHibernateAccessException:287",
                            "org.springframework.orm.jpa.JpaTransactionManager.doCommit:566")),
            of(ERROR, "customer.CustomerService.findCustomer:77", REQUEST, "Failed to load customer '{}'",
                    ScenarioUtils::email,
                    email -> at(new CannotCreateTransactionException("Could not open JPA EntityManager for transaction",
                                    at(new SQLTransientConnectionException("HikariPool-1 - Connection is not "
                                                    + "available, request timed out after " + between(30_000, 30_050)
                                                    + "ms (total=20, active=20, idle=0, "
                                                    + "waiting=" + between(1, 40) + ")"),
                                            "com.zaxxer.hikari.pool.HikariPool.createTimeoutException:714",
                                            "com.zaxxer.hikari.pool.HikariPool.getConnection:184",
                                            "com.zaxxer.hikari.HikariDataSource.getConnection:99")),
                            "org.springframework.orm.jpa.JpaTransactionManager.doBegin:466",
                            "org.springframework.transaction.interceptor.TransactionInterceptor.invoke:119")),
            of(ERROR, "customer.RegistrationService.register:58", REQUEST, "Failed to register customer '{}'",
                    ScenarioUtils::email,
                    email -> at(new DataIntegrityViolationException("could not execute statement [Duplicate entry '"
                                    + email + "' for key 'customer.uk_customer_email']",
                                    at(new SQLIntegrityConstraintViolationException("Duplicate entry '" + email
                                                    + "' for key 'customer.uk_customer_email'", "23000", 1062),
                                            "com.mysql.cj.jdbc.exceptions.SQLError.createSQLException:109",
                                            "com.mysql.cj.jdbc.ClientPreparedStatement.executeUpdate:989")),
                            HIBERNATE_DIALECT + ".convertHibernateAccessException:294",
                            "org.springframework.data.jpa.repository.support.SimpleJpaRepository.save:654")),

            // Remote services
            of(ERROR, "payment.PaymentGatewayClient.authorize:96", REQUEST, "Failed to authorize payment for order #{}",
                    ScenarioUtils::orderId,
                    id -> at(new ResourceAccessException("I/O error on POST request for "
                                    + "\"https://api.payments.example.com/v1/authorizations\": Read timed out",
                                    at(new SocketTimeoutException("Read timed out"),
                                            "sun.nio.ch.NioSocketImpl.timedRead:278",
                                            "sun.nio.ch.NioSocketImpl.implRead:304",
                                            "java.net.Socket$SocketInputStream.read:1099")),
                            "org.springframework.web.client.RestTemplate.createResourceAccessException:926",
                            "org.springframework.web.client.RestTemplate.postForObject:481")),
            of(WARN, "shipping.CarrierRateService.refreshRates:63", JOB,
                    "Failed to refresh shipping rates for carrier '{}', the previous rates are used",
                    () -> oneOf(List.of("express", "ground", "international")),
                    carrier -> at(new UnknownHostException("rates.carrier.example.com"),
                            "java.net.InetAddress$CachedLookup.get:988",
                            "java.net.InetAddress.getAllByName:1658")),
            of(ERROR, "invoice.TaxServiceClient.calculate:88", REQUEST, "Failed to calculate taxes for order #{}",
                    ScenarioUtils::orderId,
                    id -> at(new SSLHandshakeException("PKIX path validation failed: "
                                    + "java.security.cert.CertPathValidatorException: validity check failed"),
                            "sun.security.ssl.Alert.createSSLException:130",
                            "sun.security.ssl.TransportContext.fatal:378",
                            "sun.security.ssl.SSLSocketImpl.startHandshake:451")),
            of(ERROR, "search.ProductIndexer.indexProducts:119", JOB, "Failed to index a batch of {} products",
                    () -> between(100, 1_000),
                    count -> at(new ConnectException("Connection refused"),
                            "sun.nio.ch.Net.pollConnect:-2",
                            "sun.nio.ch.NioSocketImpl.connect:592",
                            "java.net.Socket.connect:751")),
            of(ERROR, "notification.EmailSender.sendConfirmation:71", JOB, "Failed to send order confirmation to '{}'",
                    ScenarioUtils::email,
                    email -> at(new MailSendException("Mail server connection failed",
                                    at(new ConnectException("Connection timed out: connect"),
                                            "sun.nio.ch.Net.connect0:-2",
                                            "java.net.Socket.connect:751")),
                            "org.springframework.mail.javamail.JavaMailSenderImpl.doSend:402",
                            "org.springframework.mail.javamail.JavaMailSenderImpl.send:350")),

            // Files
            of(ERROR, "catalog.SupplierFileParser.parsePrice:204", JOB, "Failed to import supplier file '{}'",
                    () -> "supplier_" + between(100, 999) + ".csv",
                    file -> at(new NumberFormatException("Character N is neither a decimal digit number, "
                                    + "decimal point, nor \"e\" notation exponential mark."),
                            "java.math.BigDecimal.<init>:608",
                            "java.math.BigDecimal.<init>:835")),
            of(ERROR, "invoice.InvoiceArchiver.archive:52", JOB, "Failed to archive invoice '{}'",
                    () -> "INV-" + between(100_000, 999_999) + ".pdf",
                    file -> at(new AccessDeniedException("/data/invoices/" + file),
                            "sun.nio.fs.UnixException.translateToIOException:90",
                            "java.nio.file.Files.newOutputStream:227")),
            of(WARN, "catalog.ProductImageService.loadImage:45", REQUEST,
                    "Image '{}' cannot be loaded, a placeholder is displayed",
                    () -> "SKU-" + between(10_000, 99_999) + ".jpg",
                    file -> at(new NoSuchFileException("/data/images/" + file),
                            "sun.nio.fs.UnixException.translateToIOException:92",
                            "java.nio.file.Files.newInputStream:160")),

            // Programming errors
            of(ERROR, "cart.CheckoutController.checkout:133", REQUEST, "Checkout failed for cart #{}",
                    ScenarioUtils::orderId,
                    id -> at(new NullPointerException("Cannot invoke \"Address.getCountry()\" because the return value "
                                    + "of \"Cart.getShippingAddress()\" is null"),
                            BASE_PACKAGE + "cart.PriceCalculator.calculateTotal:87")),
            of(ERROR, "promotion.PromotionService.applyPromotions:101", REQUEST,
                    "Failed to apply promotions to cart #{}",
                    ScenarioUtils::orderId,
                    id -> at(new ConcurrentModificationException(),
                            "java.util.ArrayList$Itr.checkForComodification:1095",
                            "java.util.ArrayList$Itr.next:1049")),
            of(ERROR, "order.OrderStateMachine.transition:66", REQUEST, "Failed to cancel order #{}",
                    ScenarioUtils::orderId,
                    id -> at(new IllegalStateException("Order #" + id + " cannot change from SHIPPED to CANCELLED"))),
            of(ERROR, "report.ReportService.generate:154", REQUEST, "Report '{}' was not scheduled",
                    () -> oneOf(List.of("monthly-sales", "inventory", "abandoned-carts")),
                    report -> at(new RejectedExecutionException("Task rejected from ThreadPoolExecutor[Running, "
                                    + "pool size = 8, active threads = 8, queued tasks = 100, completed tasks = "
                                    + between(1_000, 90_000) + "]"),
                            "java.util.concurrent.ThreadPoolExecutor$AbortPolicy.rejectedExecution:2081",
                            "java.util.concurrent.ThreadPoolExecutor.execute:1355")),

            // Warnings without an exception
            of(WARN, "security.LoginService.login:91", REQUEST, "Account '{}' was locked after 5 failed login attempts",
                    ScenarioUtils::email),
            of(WARN, "gateway.RateLimiter.accept:48", REQUEST, "Request rate limit exceeded by client {}",
                    ScenarioUtils::ip),
            of(WARN, "catalog.ProductRepository.search:112", REQUEST, "Slow query detected, product search took {} ms",
                    () -> between(2_000, 15_000)),
            of(WARN, "payment.PaymentService.retry:75", REQUEST,
                    "Payment for order #{} was declined by the provider, a new attempt is scheduled in 30 seconds",
                    ScenarioUtils::orderId),
            of(WARN, "inventory.StockService.reserve:83", REQUEST, "Stock is low for product SKU-{}",
                    () -> between(10_000, 99_999)),
            of(WARN, "cache.PriceCache.evict:39", JOB, "Price cache is full, {} entries were evicted",
                    () -> between(500, 10_000)),
            of(WARN, "gateway.LegacyApiFilter.filter:31", REQUEST,
                    "Deprecated API version v1 was requested by client {}",
                    ScenarioUtils::ip)
    );

    /**
     * Logs an occurrence of this scenario.
     */
    void log() {
        Object currentSubject = subject.get();
        LoggerFactory.getLogger(getLoggerName()).atLevel(level).setCause(createException(currentSubject))
                .log(message, currentSubject);
    }

    private String getLoggerName() {
        return toFrame(location).getClassName();
    }

    /**
     * Creates the exception and completes the stack traces with the application code and its callers.
     */
    private Throwable createException(Object currentSubject) {
        Throwable throwable = exception.apply(currentSubject);
        List<StackTraceElement> applicationFrames = Stream.concat(Stream.of(location), caller.stream())
                .map(LoggerScenario::toFrame).toList();
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            current.setStackTrace(Stream.concat(Stream.of(current.getStackTrace()), applicationFrames.stream())
                    .toArray(StackTraceElement[]::new));
        }
        return throwable;
    }

    private static LoggerScenario of(Level level, String location, List<String> caller, String message,
                                     Supplier<Object> subject) {
        return of(level, location, caller, message, subject, value -> null);
    }

    private static LoggerScenario of(Level level, String location, List<String> caller, String message,
                                     Supplier<Object> subject, Function<Object, Throwable> exception) {
        return new LoggerScenario(level, BASE_PACKAGE + location, caller, message, subject, exception);
    }

    /**
     * Replaces the stack trace of an exception with the frames between the application code and the failure.
     */
    private static <T extends Throwable> T at(T throwable, String... frames) {
        throwable.setStackTrace(Stream.of(frames).map(LoggerScenario::toFrame).toArray(StackTraceElement[]::new));
        return throwable;
    }

    /**
     * Parses a frame with the format {@code package.Class.method:line}, a line of -2 identifies a native method.
     */
    private static StackTraceElement toFrame(String frame) {
        int lineIndex = frame.lastIndexOf(':');
        int methodIndex = frame.lastIndexOf('.', lineIndex);
        String className = frame.substring(0, methodIndex);
        String fileName = className.substring(className.lastIndexOf('.') + 1).split("\\$")[0] + ".java";
        return new StackTraceElement(className, frame.substring(methodIndex + 1, lineIndex), fileName,
                Integer.parseInt(frame.substring(lineIndex + 1)));
    }
}
