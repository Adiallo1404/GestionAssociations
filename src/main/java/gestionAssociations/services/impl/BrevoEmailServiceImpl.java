package gestionAssociations.services.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BrevoEmailServiceImpl {

    static final Duration CONNECT_TIMEOUT =
            Duration.ofSeconds(10);

    static final Duration REQUEST_TIMEOUT =
            Duration.ofSeconds(30);

    final ObjectMapper objectMapper;

    final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(CONNECT_TIMEOUT)
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    @Value("${brevo.api.key:}")
    String apiKey;

    @Value("${brevo.api.url:https://api.brevo.com/v3/smtp/email}")
    String apiUrl;

    @Value("${brevo.expediteur:alassanediallozig@gmail.com}")
    String expediteur;

    @Value("${brevo.expediteur-name:Fedde}")
    String expediteurName;

    /**
     * Preserves compatibility with existing email services.
     */
    public boolean envoyerEmail(
            String destinataire,
            String sujet,
            String contenu) {

        EmailDeliveryResult result = envoyerEmail(
                destinataire,
                sujet,
                contenu,
                UUID.randomUUID()
        );

        return result.status() == EmailDeliveryStatus.ACCEPTED;
    }

    /**
     * Sends an email using a caller-provided idempotency key.
     */
    public EmailDeliveryResult envoyerEmail(
            String destinataire,
            String sujet,
            String contenu,
            UUID idempotencyKey) {

        validateRequest(
                destinataire,
                sujet,
                contenu,
                idempotencyKey
        );

        if (apiKey == null || apiKey.isBlank()) {

            log.error("Brevo API key is not configured");

            return new EmailDeliveryResult(
                    EmailDeliveryStatus.REJECTED,
                    null,
                    null,
                    "EMAIL_PROVIDER_NOT_CONFIGURED"
            );
        }

        HttpRequest request;

        try {

            ObjectNode payload = buildPayload(
                    destinataire,
                    sujet,
                    contenu,
                    idempotencyKey
            );

            request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .timeout(REQUEST_TIMEOUT)
                    .header("accept", "application/json")
                    .header("api-key", apiKey)
                    .header(
                            "content-type",
                            "application/json"
                    )
                    .POST(
                            HttpRequest.BodyPublishers.ofString(
                                    objectMapper.writeValueAsString(
                                            payload
                                    ),
                                    StandardCharsets.UTF_8
                            )
                    )
                    .build();

        } catch (Exception exception) {

            log.error(
                    "Brevo request preparation failed - errorType: {}",
                    exception.getClass().getSimpleName()
            );

            return new EmailDeliveryResult(
                    EmailDeliveryStatus.REJECTED,
                    null,
                    null,
                    "REQUEST_PREPARATION_FAILED"
            );
        }

        try {

            HttpResponse<String> response =
                    httpClient.send(
                            request,
                            HttpResponse.BodyHandlers.ofString(
                                    StandardCharsets.UTF_8
                            )
                    );

            return processResponse(
                    response,
                    idempotencyKey
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            log.warn(
                    "Brevo request interrupted - idempotencyKey: {}",
                    idempotencyKey
            );

            return new EmailDeliveryResult(
                    EmailDeliveryStatus.UNKNOWN,
                    null,
                    null,
                    "REQUEST_INTERRUPTED"
            );

        } catch (IOException exception) {

            log.warn(
                    "Brevo delivery uncertain - idempotencyKey: {}, errorType: {}",
                    idempotencyKey,
                    exception.getClass().getSimpleName()
            );

            return new EmailDeliveryResult(
                    EmailDeliveryStatus.UNKNOWN,
                    null,
                    null,
                    "NETWORK_ERROR"
            );

        } catch (RuntimeException exception) {

            log.error(
                    "Brevo unexpected error - idempotencyKey: {}, errorType: {}",
                    idempotencyKey,
                    exception.getClass().getSimpleName()
            );

            return new EmailDeliveryResult(
                    EmailDeliveryStatus.UNKNOWN,
                    null,
                    null,
                    "UNEXPECTED_ERROR"
            );
        }
    }

    private ObjectNode buildPayload(
            String destinataire,
            String sujet,
            String contenu,
            UUID idempotencyKey) {

        ObjectNode payload =
                objectMapper.createObjectNode();

        ObjectNode sender =
                payload.putObject("sender");

        sender.put("name", expediteurName);
        sender.put("email", expediteur);

        payload.putArray("to")
                .addObject()
                .put("email", destinataire);

        payload.put("subject", sujet);
        payload.put("textContent", contenu);

        payload.putObject("headers")
                .put(
                        "idempotencyKey",
                        idempotencyKey.toString()
                );

        return payload;
    }

    private EmailDeliveryResult processResponse(
            HttpResponse<String> response,
            UUID idempotencyKey) {

        int statusCode = response.statusCode();

        JsonNode responseBody =
                parseResponse(response.body());

        if (statusCode == 201) {

            String messageId = responseBody
                    .path("messageId")
                    .asText(null);

            log.info(
                    "Brevo email accepted - idempotencyKey: {}",
                    idempotencyKey
            );

            return new EmailDeliveryResult(
                    EmailDeliveryStatus.ACCEPTED,
                    messageId,
                    statusCode,
                    null
            );
        }

        String errorCode = responseBody
                .path("code")
                .asText("");

        if ("duplicate_parameter".equalsIgnoreCase(
                errorCode)) {

            log.warn(
                    "Brevo duplicate parameter - idempotencyKey: {}",
                    idempotencyKey
            );

            return new EmailDeliveryResult(
                    EmailDeliveryStatus.UNKNOWN,
                    null,
                    statusCode,
                    "DUPLICATE_PARAMETER"
            );
        }

        if (statusCode >= 400
                && statusCode < 500
                && statusCode != 408) {

            log.warn(
                    "Brevo request rejected - statusCode: {}, idempotencyKey: {}",
                    statusCode,
                    idempotencyKey
            );

            return new EmailDeliveryResult(
                    EmailDeliveryStatus.REJECTED,
                    null,
                    statusCode,
                    "PROVIDER_REJECTED_REQUEST"
            );
        }

        log.warn(
                "Brevo delivery uncertain - statusCode: {}, idempotencyKey: {}",
                statusCode,
                idempotencyKey
        );

        return new EmailDeliveryResult(
                EmailDeliveryStatus.UNKNOWN,
                null,
                statusCode,
                "PROVIDER_RESPONSE_UNCERTAIN"
        );
    }

    private JsonNode parseResponse(String body) {

        if (body == null || body.isBlank()) {
            return objectMapper.createObjectNode();
        }

        try {

            JsonNode result =
                    objectMapper.readTree(body);

            return result != null
                    ? result
                    : objectMapper.createObjectNode();

        } catch (IOException exception) {

            return objectMapper.createObjectNode();
        }
    }

    private void validateRequest(
            String destinataire,
            String sujet,
            String contenu,
            UUID idempotencyKey) {

        if (destinataire == null
                || destinataire.isBlank()) {

            throw new IllegalArgumentException(
                    "Email recipient is required"
            );
        }

        if (sujet == null || sujet.isBlank()) {

            throw new IllegalArgumentException(
                    "Email subject is required"
            );
        }

        if (sujet.contains("\r")
                || sujet.contains("\n")) {

            throw new IllegalArgumentException(
                    "Email subject must not contain line breaks"
            );
        }

        if (contenu == null || contenu.isBlank()) {

            throw new IllegalArgumentException(
                    "Email content is required"
            );
        }

        if (idempotencyKey == null) {

            throw new IllegalArgumentException(
                    "Email idempotency key is required"
            );
        }
    }

    public enum EmailDeliveryStatus {

        ACCEPTED,
        REJECTED,
        UNKNOWN
    }

    public record EmailDeliveryResult(
            EmailDeliveryStatus status,
            String messageId,
            Integer httpStatus,
            String errorCode
    ) {

        public boolean isAccepted() {
            return status == EmailDeliveryStatus.ACCEPTED;
        }

        public boolean isRejected() {
            return status == EmailDeliveryStatus.REJECTED;
        }

        public boolean isUnknown() {
            return status == EmailDeliveryStatus.UNKNOWN;
        }
    }
}