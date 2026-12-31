package net.microfalx.bootstrap.core.utils;

import org.springframework.core.retry.*;
import org.springframework.util.backoff.FixedBackOff;

import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static net.microfalx.lang.ArgumentUtils.requireNonNull;

/**
 * Utilities around Spring's retry support.
 */
public class RetryUtils {

    /**
     * The maximum number of retries, in addition to the initial attempt.
     */
    private static final int MAX_RETRIES = 2;

    private RetryUtils() {
    }

    /**
     * Creates a template which retries any failure immediately, up to 3 attempts in total.
     *
     * @return a non-null instance
     */
    public static RetryTemplate createTemplate() {
        return createTemplate(throwable -> true);
    }

    /**
     * Creates a template which retries the accepted failures immediately, up to 3 attempts in total.
     *
     * @param retryable a predicate which returns {@code true} if the operation can be retried after the failure
     * @return a non-null instance
     */
    public static RetryTemplate createTemplate(Predicate<Throwable> retryable) {
        requireNonNull(retryable);
        RetryPolicy policy = RetryPolicy.builder().backOff(new FixedBackOff(0, MAX_RETRIES))
                .predicate(retryable).build();
        return new RetryTemplate(policy);
    }

    /**
     * Creates a template which retries any failure immediately, up to 3 attempts in total, and calls a listener
     * after each failed attempt (including the first and the last one).
     *
     * @param listener the listener
     * @return a non-null instance
     */
    public static RetryTemplate createTemplateWithListener(Consumer<Throwable> listener) {
        requireNonNull(listener);
        RetryTemplate template = createTemplate();
        template.setRetryListener(new FailureListener(listener));
        return template;
    }

    /**
     * Executes an operation and, if all attempts failed, throws the last failure instead of a {@link RetryException}.
     *
     * @param template the template
     * @param callable the operation
     * @param <T>      the result type
     * @return the result
     * @throws Exception the failure raised by the last attempt
     */
    public static <T> T execute(RetryTemplate template, Callable<T> callable) throws Exception {
        requireNonNull(template);
        requireNonNull(callable);
        try {
            return template.execute(callable::call);
        } catch (RetryException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception exception) throw exception;
            if (cause instanceof Error error) throw error;
            throw e;
        }
    }

    private record FailureListener(Consumer<Throwable> listener) implements RetryListener {

        @Override
        public void onRetryableExecution(RetryPolicy retryPolicy, Retryable<?> retryable, RetryState retryState) {
            if (!retryState.isSuccessful()) listener.accept(retryState.getLastException());
        }
    }
}
