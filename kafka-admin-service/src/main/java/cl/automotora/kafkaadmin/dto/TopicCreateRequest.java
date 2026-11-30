package cl.automotora.kafkaadmin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public record TopicCreateRequest(
        @NotBlank String name,
        @Min(1) int partitions,
        @Min(1) int replicationFactor,
        Map<String, String> configs) {
}
