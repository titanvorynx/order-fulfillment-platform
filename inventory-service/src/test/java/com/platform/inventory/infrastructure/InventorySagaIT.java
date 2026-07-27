package com.platform.inventory.infrastructure;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
class InventorySagaIT {

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.7.0"));

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    private KafkaProducer<String, String> producer;
    private KafkaConsumer<String, String> consumer;

    @BeforeEach
    void setUp() {
        Properties producerProps = new Properties();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producer = new KafkaProducer<>(producerProps);

        Properties consumerProps = new Properties();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "test-consumer-" + UUID.randomUUID());
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumer = new KafkaConsumer<>(consumerProps);
        consumer.subscribe(List.of("inventory.reserved", "inventory.rejected"));
        consumer.poll(Duration.ofMillis(500));
    }

    @AfterEach
    void tearDown() {
        producer.close();
        consumer.close();
    }

    @Test
    void reservesStockAndEmitsInventoryReservedWhenAvailable() {
        long orderId = 1001L;
        String orderCreatedJson = """
                {"eventId":"%s","occurredAt":"2026-01-01T00:00:00Z","orderId":%d,"customerId":"customer-1",
                 "productId":"demo-widget","quantity":5,"amount":50.00,"currency":"EUR"}
                """.formatted(UUID.randomUUID(), orderId);

        producer.send(new ProducerRecord<>("order.created", String.valueOf(orderId), orderCreatedJson));
        producer.flush();

        ConsumerRecord<String, String> record = pollForRecord("inventory.reserved", Duration.ofSeconds(15));

        assertThat(record).isNotNull();
        assertThat(record.value()).contains("\"orderId\":" + orderId);
    }

    @Test
    void rejectsReservationWhenStockIsInsufficient() {
        long orderId = 1002L;
        String orderCreatedJson = """
                {"eventId":"%s","occurredAt":"2026-01-01T00:00:00Z","orderId":%d,"customerId":"customer-1",
                 "productId":"limited-edition-gadget","quantity":50,"amount":500.00,"currency":"EUR"}
                """.formatted(UUID.randomUUID(), orderId);

        producer.send(new ProducerRecord<>("order.created", String.valueOf(orderId), orderCreatedJson));
        producer.flush();

        ConsumerRecord<String, String> record = pollForRecord("inventory.rejected", Duration.ofSeconds(15));

        assertThat(record).isNotNull();
        assertThat(record.value()).contains("\"orderId\":" + orderId);
    }

    @Test
    void duplicateOrderCreatedEventIsProcessedOnlyOnce() {
        long orderId = 1003L;
        String eventId = UUID.randomUUID().toString();
        String orderCreatedJson = """
                {"eventId":"%s","occurredAt":"2026-01-01T00:00:00Z","orderId":%d,"customerId":"customer-1",
                 "productId":"demo-widget","quantity":2,"amount":20.00,"currency":"EUR"}
                """.formatted(eventId, orderId);

        producer.send(new ProducerRecord<>("order.created", String.valueOf(orderId), orderCreatedJson));
        producer.send(new ProducerRecord<>("order.created", String.valueOf(orderId), orderCreatedJson));
        producer.flush();

        ConsumerRecord<String, String> first = pollForRecord("inventory.reserved", Duration.ofSeconds(15));
        assertThat(first).isNotNull();

        ConsumerRecords<String, String> extra = consumer.poll(Duration.ofSeconds(5));
        long reservedEventsForOrder = extra.records("inventory.reserved").spliterator().estimateSize();

        assertThat(reservedEventsForOrder).isZero();
    }

    private ConsumerRecord<String, String> pollForRecord(String topic, Duration timeout) {
        long deadline = System.currentTimeMillis() + timeout.toMillis();
        while (System.currentTimeMillis() < deadline) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));
            for (ConsumerRecord<String, String> record : records) {
                if (record.topic().equals(topic)) {
                    return record;
                }
            }
        }
        return null;
    }
}
