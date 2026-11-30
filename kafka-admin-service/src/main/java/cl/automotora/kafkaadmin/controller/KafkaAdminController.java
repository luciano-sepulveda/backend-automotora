package cl.automotora.kafkaadmin.controller;

import cl.automotora.kafkaadmin.dto.ConsumerGroupDetail;
import cl.automotora.kafkaadmin.dto.ConsumerGroupSummary;
import cl.automotora.kafkaadmin.dto.PartitionCountRequest;
import cl.automotora.kafkaadmin.dto.TopicConfigRequest;
import cl.automotora.kafkaadmin.dto.TopicCreateRequest;
import cl.automotora.kafkaadmin.service.KafkaTopicService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/kafka")
public class KafkaAdminController {
    private final KafkaTopicService service;

    public KafkaAdminController(KafkaTopicService service) {
        this.service = service;
    }

    @PostMapping("/topics")
    public ResponseEntity<Void> createTopic(@Valid @RequestBody TopicCreateRequest request) {
        service.createTopic(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/topics")
    public List<String> listTopics() {
        return service.listTopics();
    }

    @GetMapping("/topics/{topic}")
    public Map<String, Object> describeTopic(@PathVariable String topic) {
        return service.describeTopic(topic);
    }

    @DeleteMapping("/topics/{topic}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTopic(@PathVariable String topic) {
        service.deleteTopic(topic);
    }

    @PutMapping("/topics/{topic}/partitions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void increasePartitions(@PathVariable String topic,
                                   @Valid @RequestBody PartitionCountRequest request) {
        service.increasePartitions(topic, request.partitions());
    }

    @PutMapping("/topics/{topic}/config")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateTopicConfig(@PathVariable String topic,
                                  @Valid @RequestBody TopicConfigRequest request) {
        service.updateTopicConfig(topic, request.configs());
    }

    @GetMapping("/consumer-groups")
    public List<ConsumerGroupSummary> listConsumerGroups() {
        return service.listConsumerGroups();
    }

    @GetMapping("/consumer-groups/{id}")
    public ConsumerGroupDetail describeConsumerGroup(@PathVariable String id) {
        return service.describeConsumerGroup(id);
    }
}
