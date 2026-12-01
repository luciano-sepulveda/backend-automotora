package cl.automotora.kafkaadmin.service;

import cl.automotora.kafkaadmin.dto.ConsumerGroupDetail;
import cl.automotora.kafkaadmin.dto.ConsumerGroupSummary;
import cl.automotora.kafkaadmin.dto.PartitionLag;
import cl.automotora.kafkaadmin.dto.TopicCreateRequest;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.admin.NewPartitions;
import org.apache.kafka.clients.admin.ConsumerGroupDescription;
import org.apache.kafka.clients.admin.Config;
import org.apache.kafka.clients.admin.ConfigEntry;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.clients.admin.OffsetSpec;
import org.apache.kafka.clients.admin.ListOffsetsResult;
import org.apache.kafka.common.KafkaFuture;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.config.ConfigResource;
import org.apache.kafka.clients.admin.AlterConfigOp;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
public class KafkaTopicService {
    private final AdminClient adminClient;

    public KafkaTopicService(AdminClient adminClient) {
        this.adminClient = adminClient;
    }

    public void createTopic(TopicCreateRequest request) {
        if (request.replicationFactor() < 1 || request.replicationFactor() > 3) {
            throw new IllegalArgumentException("replicationFactor debe estar entre 1 y 3 para este clúster");
        }
        NewTopic topic = new NewTopic(request.name(), request.partitions(), (short) request.replicationFactor());
        if (request.configs() != null && !request.configs().isEmpty()) {
            topic.configs(request.configs());
        }
        await(adminClient.createTopics(List.of(topic)).all());
    }

    public List<String> listTopics() {
        return await(adminClient.listTopics().names()).stream().sorted().toList();
    }

    public Map<String, Object> describeTopic(String name) {
        var description = await(adminClient.describeTopics(Set.of(name)).all()).get(name);
        ConfigResource resource = new ConfigResource(ConfigResource.Type.TOPIC, name);
        Config config = await(adminClient.describeConfigs(Set.of(resource)).all()).get(resource);
        List<Map<String, Object>> partitions = description.partitions().stream().map(partition -> Map.<String, Object>of(
                "partition", partition.partition(),
                "leader", partition.leader() == null ? -1 : partition.leader().id(),
                "replicas", partition.replicas().stream().map(node -> node.id()).toList(),
                "isr", partition.isr().stream().map(node -> node.id()).toList())).toList();
        Map<String, String> configs = config.entries().stream().collect(Collectors.toMap(
                ConfigEntry::name, ConfigEntry::value));
        return Map.of("name", description.name(), "partitions", partitions, "configs", configs);
    }

    public void deleteTopic(String name) {
        await(adminClient.deleteTopics(List.of(name)).all());
    }

    public void increasePartitions(String name, int partitionCount) {
        if (partitionCount < 1) {
            throw new IllegalArgumentException("partitions debe ser positivo");
        }
        await(adminClient.createPartitions(Map.of(name, NewPartitions.increaseTo(partitionCount))).all());
    }

    public void updateTopicConfig(String name, Map<String, String> configs) {
        ConfigResource resource = new ConfigResource(ConfigResource.Type.TOPIC, name);
        List<AlterConfigOp> operations = configs.entrySet().stream()
                .map(entry -> new AlterConfigOp(new ConfigEntry(entry.getKey(), entry.getValue()),
                        AlterConfigOp.OpType.SET)).toList();
        await(adminClient.incrementalAlterConfigs(Map.of(resource, operations)).all());
    }

    public List<ConsumerGroupSummary> listConsumerGroups() {
        List<String> groupIds = await(adminClient.listConsumerGroups().all()).stream()
                .map(group -> group.groupId()).toList();
        if (groupIds.isEmpty()) {
            return List.of();
        }
        Map<String, ConsumerGroupDescription> descriptions = await(
                adminClient.describeConsumerGroups(groupIds).all());
        return groupIds.stream().map(groupId -> {
            ConsumerGroupDescription group = descriptions.get(groupId);
            return new ConsumerGroupSummary(groupId, group.state().toString(), group.members().size());
        }).toList();
    }

    public ConsumerGroupDetail describeConsumerGroup(String groupId) {
        ConsumerGroupDescription description = await(
                adminClient.describeConsumerGroups(Set.of(groupId)).all()).get(groupId);
        Map<TopicPartition, OffsetAndMetadata> committed = await(
                adminClient.listConsumerGroupOffsets(groupId).partitionsToOffsetAndMetadata());
        Map<TopicPartition, OffsetSpec> latestRequests = new HashMap<>();
        committed.keySet().forEach(partition -> latestRequests.put(partition, OffsetSpec.latest()));
        Map<TopicPartition, ListOffsetsResult.ListOffsetsResultInfo> latest = latestRequests.isEmpty()
                ? Map.of() : await(adminClient.listOffsets(latestRequests).all());
        List<PartitionLag> lag = committed.entrySet().stream().map(entry -> {
            long endOffset = latest.get(entry.getKey()).offset();
            long currentOffset = entry.getValue().offset();
            return new PartitionLag(entry.getKey().topic(), entry.getKey().partition(), currentOffset,
                    endOffset, Math.max(0, endOffset - currentOffset));
        }).toList();
        return new ConsumerGroupDetail(groupId, description.state().toString(),
                description.members().size(), lag);
    }

    private static <T> T await(KafkaFuture<T> future) {
        try {
            return future.get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operación de administración Kafka interrumpida", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("Falló la operación de administración Kafka",
                    exception.getCause());
        }
    }
}
