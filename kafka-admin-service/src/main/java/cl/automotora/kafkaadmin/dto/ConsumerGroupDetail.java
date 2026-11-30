package cl.automotora.kafkaadmin.dto;

import java.util.List;

public record ConsumerGroupDetail(String groupId, String state, int members, List<PartitionLag> partitions) {
}
