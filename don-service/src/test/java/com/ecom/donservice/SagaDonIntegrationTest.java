package com.ecom.donservice;

import com.ecom.contratevent.client.CommandeClientRefuseeEvent;
import com.ecom.contratevent.client.CommandeClientValideeEvent;
import com.ecom.contratevent.catalogue.CommandeProduitReserveeEvent;
import com.ecom.contratevent.commande.CommandeCreeeEvent;
import com.ecom.donservice.entity.StatutDon;
import com.ecom.donservice.feignClient.ActionDto;
import com.ecom.donservice.feignClient.ResilientRequests;
import com.ecom.donservice.feignClient.UserDto;
import com.ecom.donservice.repository.DonRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.TestInstance;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.context.DynamicPropertyRegistry;
import java.util.Map;
import java.util.UUID;


import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:saga-test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@Import(SagaDonIntegrationTest.ServicesTest.class)
@DirtiesContext
@EnabledIfSystemProperty(named = "saga.integration", matches = "true")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestExecutionListeners(listeners = DependencyInjectionTestExecutionListener.class,
        mergeMode = TestExecutionListeners.MergeMode.REPLACE_DEFAULTS)
class SagaDonIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired DonRepository dons;
    @Autowired KafkaTemplate<String, Object> kafka;
    @Autowired KafkaListenerEndpointRegistry listeners;
    private static final String PREFIX = "test-" + UUID.randomUUID();
    private static final List<String> TOPICS = List.of("saga.commande.creee", "saga.commande.confirmee",
            "saga.commande.annulee", "saga.client.validee", "saga.client.refusee",
            "saga.produit.reservee", "saga.produit.refusee");

    private static String topic(String name) { return PREFIX + "." + name; }

    @DynamicPropertySource
    static void topics(DynamicPropertyRegistry properties) throws Exception {
        try (var admin = Admin.create(Map.of("bootstrap.servers", "localhost:9092"))) {
            admin.createTopics(TOPICS.stream().map(name -> new NewTopic(topic(name), 1, (short) 1)).toList())
                    .all().get();
        }
        properties.add("app.kafka.topic.commande-creee", () -> topic("saga.commande.creee"));
        properties.add("app.kafka.topic.commande-confirmee", () -> topic("saga.commande.confirmee"));
        properties.add("app.kafka.topic.commande-annulee", () -> topic("saga.commande.annulee"));
        properties.add("app.kafka.topic.client-validee", () -> topic("saga.client.validee"));
        properties.add("app.kafka.topic.client-refusee", () -> topic("saga.client.refusee"));
        properties.add("app.kafka.topic.produit-reservee", () -> topic("saga.produit.reservee"));
        properties.add("app.kafka.topic.produit-refusee", () -> topic("saga.produit.refusee"));
    }

    @AfterAll
    void nettoyer() throws Exception {
        listeners.stop();
        try (var admin = Admin.create(Map.of("bootstrap.servers", "localhost:9092"))) {
            admin.deleteTopics(TOPICS.stream().map(SagaDonIntegrationTest::topic).toList()).all().get();
        }
    }
    @TestConfiguration
    static class ServicesTest {
        @Bean @Primary
        ResilientRequests services() {
            return new ResilientRequests(null, null) {
                @Override public UserDto getUserByIdCreation(Long id) {
                    UserDto user = new UserDto();
                    user.setId(id);
                    user.setEtat(1);
                    return user;
                }
                @Override public ActionDto getActionByIdCreation(Long id) {
                    ActionDto action = new ActionDto();
                    action.setId(id);
                    action.setStatut("OUVERTE");
                    return action;
                }
            };
        }
    }

    @Test
    void creationIdempotenceConfirmationEtAnnulation() throws Exception {
        var props = new java.util.Properties();
        props.put("bootstrap.servers", "localhost:9092");
        props.put("group.id", "verification-" + System.nanoTime());
        props.put("auto.offset.reset", "earliest");
        try (var consumer = new KafkaConsumer<String, String>(props, new StringDeserializer(), new StringDeserializer())) {
            var partition = new TopicPartition(topic("saga.commande.creee"), 0);
            consumer.assign(List.of(partition));
            consumer.seekToBeginning(List.of(partition));
            long id = creer("test-confirmation");
            var created = consumer.poll(Duration.ofSeconds(15));
            assertThat(created.count()).isEqualTo(1);
            var event = json.readValue(created.iterator().next().value(), CommandeCreeeEvent.class);
            assertThat(dons.findById(id)).isPresent();
            assertThat(creer("test-confirmation")).isEqualTo(id);
            assertThat(consumer.poll(Duration.ofSeconds(2)).count()).isZero();

            kafka.send(topic("saga.client.validee"), String.valueOf(id),
                    new CommandeClientValideeEvent(event.envelope())).get();
            kafka.send(topic("saga.produit.reservee"), String.valueOf(id),
                    new CommandeProduitReserveeEvent(event.envelope())).get();
            await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                    assertThat(dons.findById(id).orElseThrow().getStatut()).isEqualTo(StatutDon.VALIDE));

            long cancelledId = creer("test-annulation");
            var second = consumer.poll(Duration.ofSeconds(15));
            assertThat(second.count()).isEqualTo(1);
            var cancelled = json.readValue(second.iterator().next().value(), CommandeCreeeEvent.class);
            kafka.send(topic("saga.client.refusee"), String.valueOf(cancelledId),
                    new CommandeClientRefuseeEvent(cancelled.envelope(), "Refus de test")).get();
            await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                    assertThat(dons.findById(cancelledId).orElseThrow().getStatut()).isEqualTo(StatutDon.ANNULE));
        }
    }

    private long creer(String key) throws Exception {
        String response = mvc.perform(post("/dons/new").header("idempotencyKey", key)
                        .contentType("application/json")
                        .content("{\"userId\":1,\"actionId\":2,\"montant\":10}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asLong();
    }
}
