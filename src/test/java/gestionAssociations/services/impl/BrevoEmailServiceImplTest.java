package gestionAssociations.services.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;

class BrevoEmailServiceImplTest {
    @Test void missingKeyFailsWithoutNetwork() {
        var service = new BrevoEmailServiceImpl(new ObjectMapper());
        ReflectionTestUtils.setField(service, "apiKey", "");
        assertThat(service.envoyerEmail("member@example.test", "Subject", "Body", UUID.randomUUID()).isRejected()).isTrue();
    }
    @Test void localProviderAcceptsMessage() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v3/smtp/email", exchange -> {
            exchange.getRequestBody().readAllBytes();
            byte[] body = "{\"messageId\":\"mock-id\"}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(201, body.length);
            try (var output = exchange.getResponseBody()) { output.write(body); }
        });
        server.start();
        try {
            var service = new BrevoEmailServiceImpl(new ObjectMapper());
            ReflectionTestUtils.setField(service, "apiKey", "mock-key");
            ReflectionTestUtils.setField(service, "apiUrl", "http://127.0.0.1:" + server.getAddress().getPort() + "/v3/smtp/email");
            ReflectionTestUtils.setField(service, "expediteur", "sender@example.test");
            ReflectionTestUtils.setField(service, "expediteurName", "Test");
            var result = service.envoyerEmail("member@example.test", "Subject", "Body", UUID.randomUUID());
            assertThat(result.isAccepted()).isTrue();
            assertThat(result.messageId()).isEqualTo("mock-id");
        } finally { server.stop(0); }
    }
}
