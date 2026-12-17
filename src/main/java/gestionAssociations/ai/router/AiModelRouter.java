package gestionAssociations.ai.router;

import gestionAssociations.ai.provider.AiProviderRegistry;
import gestionAssociations.enums.AiProvider;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.BooleanSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AiModelRouter {

    private static final Pattern RETRY_DELAY_PATTERN =
            Pattern.compile(
                    "try again in\\s+(?:(\\d+(?:\\.\\d+)?)m\\s*)?(\\d+(?:\\.\\d+)?)s",
                    Pattern.CASE_INSENSITIVE
            );

    final AiProviderRegistry aiProviderRegistry;

    @Value("${ai.routing.default-provider:OPENAI}")
    AiProvider defaultProvider;

    @Value("${ai.routing.fallback-enabled:true}")
    boolean fallbackEnabled;

    @Value("${ai.routing.retry.max-attempts:3}")
    int maxAttempts;

    @Value("${ai.routing.retry.initial-delay-ms:2000}")
    long initialDelayMs;

    @Value("${ai.routing.retry.max-delay-ms:60000}")
    long maxDelayMs;

    /**
     * Executes a model request using the default provider.
     */
    public <T> RoutingResult<T> execute(
            Function<ChatClient, T> operation) {

        return execute(defaultProvider, operation);
    }

    /**
     * Executes a model request with bounded retries and fallback.
     * The operation must not execute business actions.
     */
    public <T> RoutingResult<T> execute(
            AiProvider preferredProvider,
            Function<ChatClient, T> operation) {

        return executeStreaming(preferredProvider, operation, () -> false);
    }

    /** Prevents retries and fallback after a response has been published. */
    public <T> RoutingResult<T> executeStreaming(
            AiProvider preferredProvider,
            Function<ChatClient, T> operation,
            BooleanSupplier published) {

        Objects.requireNonNull(operation, "AI operation is required");
        Objects.requireNonNull(published, "Publication state is required");

        AiProvider primaryProvider = preferredProvider != null
                ? preferredProvider
                : defaultProvider;

        List<AiProvider> candidates =
                resolveProviders(primaryProvider);

        RuntimeException previousFailure = null;

        long startedAt = System.nanoTime();

        for (int index = 0; index < candidates.size(); index++) {

            AiProvider provider = candidates.get(index);

            ChatClient chatClient =
                    aiProviderRegistry.getClient(provider);

            try {

                T response = executeWithRetry(
                        provider,
                        chatClient,
                        operation, published
                );

                long responseTimeMs = elapsedTimeMs(startedAt);

                log.info(
                        "AI routing end ok - provider: {}, fallback: {}, durationMs: {}",
                        provider,
                        index > 0,
                        responseTimeMs
                );

                return new RoutingResult<>(
                        response,
                        provider,
                        index > 0,
                        responseTimeMs
                );

            } catch (RuntimeException exception) {

                if (previousFailure != null
                        && previousFailure != exception) {

                    exception.addSuppressed(previousFailure);
                }

                boolean hasNextProvider =
                        index < candidates.size() - 1;

                if (published.getAsBoolean() || Thread.currentThread().isInterrupted()
                        || !hasNextProvider
                        || !isFallbackEligible(exception)) {

                    log.error(
                            "AI routing failed - provider: {}, errorType: {}",
                            provider,
                            exception.getClass().getSimpleName(),
                            exception
                    );

                    throw exception;
                }

                previousFailure = exception;

                log.warn(
                        "AI provider unavailable - provider: {}, nextProvider: {}, errorType: {}",
                        provider,
                        candidates.get(index + 1),
                        exception.getClass().getSimpleName()
                );
            }
        }

        throw new IllegalStateException(
                "No AI provider available"
        );
    }

    /**
     * Retries temporary provider failures without restarting the agent.
     */
    private <T> T executeWithRetry(
            AiProvider provider,
            ChatClient chatClient,
            Function<ChatClient, T> operation,
            BooleanSupplier published) {

        int attempts = Math.max(1, maxAttempts);

        for (int attempt = 1; attempt <= attempts; attempt++) {

            try {

                return Objects.requireNonNull(
                        operation.apply(chatClient),
                        "AI provider returned a null response"
                );

            } catch (RuntimeException exception) {

                boolean rateLimited = isRateLimitError(exception);

                boolean retryable =
                        rateLimited || isFallbackEligible(exception);

                if (published.getAsBoolean() || Thread.currentThread().isInterrupted()
                        || !retryable
                        || attempt >= attempts) {

                    throw exception;
                }

                long delayMs = resolveRetryDelay(
                        exception,
                        attempt
                );

                if (delayMs > Math.max(0, maxDelayMs)) {

                    log.warn(
                            "AI retry delay exceeds limit - provider: {}, delayMs: {}",
                            provider,
                            delayMs
                    );

                    throw exception;
                }

                log.warn(
                        "AI retry scheduled - provider: {}, attempt: {}/{}, rateLimited: {}, delayMs: {}",
                        provider,
                        attempt + 1,
                        attempts,
                        rateLimited,
                        delayMs
                );

                waitBeforeRetry(delayMs);
            }
        }

        throw new IllegalStateException(
                "AI retry attempts exhausted"
        );
    }

    /**
     * Detects rate limits even when wrapped in a non-transient exception.
     */
    private boolean isRateLimitError(Throwable exception) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof RestClientResponseException responseException
                    && responseException.getStatusCode().value() == 429) {

                return true;
            }

            String message = cause.getMessage();

            if (message != null) {

                String normalized =
                        message.toLowerCase(Locale.ROOT).strip();

                if (normalized.contains("rate_limit_exceeded")
                        || normalized.contains("rate limit reached")
                        || normalized.contains("429 too many requests")
                        || normalized.startsWith("429 -")
                        || normalized.startsWith("429:")) {

                    return true;
                }
            }

            cause = cause.getCause();
        }

        return false;
    }

    /**
     * Resolves the provider retry delay or applies exponential backoff.
     */
    private long resolveRetryDelay(
            Throwable exception,
            int attempt) {

        long providerDelayMs =
                extractProviderRetryDelay(exception);

        long backoffMs = Math.max(1000L, initialDelayMs);

        for (int index = 1; index < attempt; index++) {

            if (backoffMs > Long.MAX_VALUE / 2) {
                backoffMs = Long.MAX_VALUE;
                break;
            }

            backoffMs *= 2;
        }

        if (providerDelayMs >= 0) {

            long safeDelayMs =
                    providerDelayMs > Long.MAX_VALUE - 1000
                            ? Long.MAX_VALUE
                            : providerDelayMs + 1000;

            return Math.max(backoffMs, safeDelayMs);
        }

        return backoffMs;
    }

    private long extractProviderRetryDelay(
            Throwable exception) {

        Throwable cause = exception;

        long detectedDelayMs = -1;

        while (cause != null) {

            if (cause instanceof RestClientResponseException responseException
                    && responseException.getResponseHeaders() != null) {

                String retryAfter = responseException
                        .getResponseHeaders()
                        .getFirst("Retry-After");

                if (retryAfter != null) {

                    try {

                        double seconds =
                                Double.parseDouble(retryAfter.trim());

                        if (Double.isFinite(seconds) && seconds >= 0) {

                            detectedDelayMs = Math.max(
                                    detectedDelayMs,
                                    (long) Math.ceil(seconds * 1000)
                            );
                        }

                    } catch (NumberFormatException ignored) {
                        // Fall back to the provider error message.
                    }
                }
            }

            String message = cause.getMessage();

            if (message != null) {

                Matcher matcher =
                        RETRY_DELAY_PATTERN.matcher(message);

                if (matcher.find()) {

                    try {

                        double minutes = matcher.group(1) != null
                                ? Double.parseDouble(matcher.group(1))
                                : 0;

                        double seconds =
                                Double.parseDouble(matcher.group(2));

                        double totalSeconds =
                                minutes * 60 + seconds;

                        if (Double.isFinite(totalSeconds)
                                && totalSeconds >= 0) {

                            detectedDelayMs = Math.max(
                                    detectedDelayMs,
                                    (long) Math.ceil(totalSeconds * 1000)
                            );
                        }

                    } catch (NumberFormatException ignored) {
                        // Use the configured backoff.
                    }
                }
            }

            cause = cause.getCause();
        }

        return detectedDelayMs;
    }

    private void waitBeforeRetry(long delayMs) {

        try {

            Thread.sleep(delayMs);

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "AI retry interrupted",
                    exception
            );
        }
    }

    public AiProvider getDefaultProvider() {

        return defaultProvider;
    }

    private List<AiProvider> resolveProviders(
            AiProvider primaryProvider) {

        if (!aiProviderRegistry.isSupported(primaryProvider)) {

            throw new IllegalArgumentException(
                    "Unsupported AI provider: " + primaryProvider
            );
        }

        List<AiProvider> providers = new ArrayList<>();

        providers.add(primaryProvider);

        if (fallbackEnabled) {

            for (AiProvider provider : AiProvider.values()) {

                if (provider != primaryProvider
                        && aiProviderRegistry.isSupported(provider)) {

                    providers.add(provider);
                }
            }
        }

        return providers;
    }

    private boolean isFallbackEligible(Throwable exception) {

        if (isRateLimitError(exception)) {
            return true;
        }

        Throwable cause = exception;

        boolean transientFailure = false;

        while (cause != null) {

            if (cause instanceof NonTransientAiException) {
                return false;
            }

            if (cause instanceof TransientAiException
                    || cause instanceof ResourceAccessException) {

                transientFailure = true;
            }

            cause = cause.getCause();
        }

        return transientFailure;
    }

    private long elapsedTimeMs(long startedAt) {

        return (System.nanoTime() - startedAt) / 1_000_000;
    }

    public record RoutingResult<T>(
            T response,
            AiProvider provider,
            boolean fallbackUsed,
            long responseTimeMs
    ) {
    }
}
