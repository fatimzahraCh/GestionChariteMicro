package com.example.notification;

import com.ecom.contratevent.commande.CommandeAnnuleeEvent;
import com.ecom.contratevent.commande.CommandeConfirmeeEvent;
import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
        "spring.cloud.config.enabled=false", "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
        "spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer"
})
@EnabledIfSystemProperty(named = "saga.integration", matches = "true")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestExecutionListeners(listeners = DependencyInjectionTestExecutionListener.class,
        mergeMode = TestExecutionListeners.MergeMode.REPLACE_DEFAULTS)
class NotificationSagaIntegrationTest {
    private static final String ID = UUID.randomUUID().toString();
    private static final String EMAIL = "saga-" + ID + "@example.com";
    private static final String CONFIRMATION = "test-" + ID + ".confirmee";
    private static final String ANNULATION = "test-" + ID + ".annulee";
    private static HttpServer users;

    @Autowired KafkaTemplate<String, String> kafka;
    @Autowired ObjectMapper json;
    @Autowired KafkaListenerEndpointRegistry listeners;

    @DynamicPropertySource
    static void prepare(DynamicPropertyRegistry properties) throws Exception {
        try (var admin = Admin.create(Map.of("bootstrap.servers", "localhost:9092"))) {
            admin.createTopics(List.of(new NewTopic(CONFIRMATION, 1, (short) 1),
                    new NewTopic(ANNULATION, 1, (short) 1))).all().get();
        }
        users = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        users.createContext("/users/1", exchange -> {
            byte[] body = ("{\"email\":\"" + EMAIL + "\"}").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            try (var out = exchange.getResponseBody()) { out.write(body); }
        });
        users.start();
        properties.add("app.user-service.url", () -> "http://127.0.0.1:" + users.getAddress().getPort());
        properties.add("app.kafka.topic.commande-confirmee", () -> CONFIRMATION);
        properties.add("app.kafka.topic.commande-annulee", () -> ANNULATION);
        properties.add("spring.kafka.consumer.group-id", () -> "notification-test-" + ID);
    }

    @Test
    void confirmationEtAnnulationArriventDansMailpit() throws Exception {
        var payload = new CommandePayload("123", "1", java.math.BigDecimal.TEN, Instant.now(), List.of());
        var envelope = new EnvelopeEvenement<>(UUID.randomUUID().toString(), 1, Instant.now(), ID, ID, payload);
        kafka.send(CONFIRMATION, "123", json.writeValueAsString(new CommandeConfirmeeEvent(envelope))).get();
        kafka.send(ANNULATION, "123", json.writeValueAsString(new CommandeAnnuleeEvent(envelope, "Refus de test"))).get();
        var client = HttpClient.newHttpClient();
        await().atMost(Duration.ofSeconds(30)).untilAsserted(() -> {
            var request = HttpRequest.newBuilder(URI.create("http://localhost:8025/api/v1/messages?limit=100")).GET().build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            assertThat(response.statusCode()).isEqualTo(200);
            var subjects = new java.util.ArrayList<String>();
            for (var message : json.readTree(response.body()).path("messages")) {
                for (var recipient : message.path("To")) {
                    if (EMAIL.equals(recipient.path("Address").asText())) {
                        subjects.add(message.path("Subject").asText());
                    }
                }
            }
            assertThat(subjects).contains("Don confirmé", "Don annulé");
        });
    }

    @AfterAll
    void nettoyer() throws Exception {
        listeners.stop();
        if (users != null) users.stop(0);
        try (var admin = Admin.create(Map.of("bootstrap.servers", "localhost:9092"))) {
            admin.deleteTopics(List.of(CONFIRMATION, ANNULATION)).all().get();
        }
    }
}
