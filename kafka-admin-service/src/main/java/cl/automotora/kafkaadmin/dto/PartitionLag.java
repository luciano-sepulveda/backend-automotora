package cl.automotora.kafkaadmin.dto;

public record PartitionLag(String topic, int partition, long currentOffset, long endOffset, long lag) {
}
