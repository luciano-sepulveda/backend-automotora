package cl.automotora.kafkaadmin.service;

import cl.automotora.kafkaadmin.dto.TopicCreateRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class KafkaTopicServiceTest {
    @Test
    void rejectsReplicationFactorOutsideThreeBrokerCluster() {
        KafkaTopicService service = new KafkaTopicService(null);

        assertThrows(IllegalArgumentException.class, () -> service.createTopic(
                new TopicCreateRequest("test-topic", 1, 4, null)));
        assertThrows(IllegalArgumentException.class, () -> service.createTopic(
                new TopicCreateRequest("test-topic", 1, 0, null)));
    }
}
