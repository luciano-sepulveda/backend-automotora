package cl.automotora.kafkaadmin.dto;

import jakarta.validation.constraints.Min;

public record PartitionCountRequest(@Min(1) int partitions) {
}
