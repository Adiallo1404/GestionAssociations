package gestionAssociations.services.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Slf4j
@Service
public class BrevoEmailServiceImpl {

    @Value("${brevo.api.key:}")
    private String apiKey;

    @Value("${brevo.api.url:https://api.brevo.com/v3/smtp/email}")
    private String apiUrl;

    @Value("${brevo.expediteur:alassanediallozig@gmail.com}")
    private String expediteur;

    public boolean envoyerEmail(String destinataire, String sujet, String contenu) {
        try {
            String body = """
                    {
                        "sender": {"name": "GestAssoc", "email": "%s"},
                        "to": [{"email": "%s"}],
                        "subject": "%s",
                        "textContent": "%s"
                    }
                    """.formatted(
                    expediteur,
                    destinataire,
                    sujet,
                    contenu.replace("\"", "'").replace("\n", "\\n")
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("accept", "application/json")
                    .header("api-key", apiKey)
                    .header("content-type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201) {
                log.info("Brevo: email envoyé à {} ✅", destinataire);
                return true;
            } else {
                log.error("Brevo: erreur {} - {}", response.statusCode(), response.body());
                return false;
            }
        } catch (Exception e) {
            log.error("Brevo: exception - {}", e.getMessage());
            return false;
        }
    }
}