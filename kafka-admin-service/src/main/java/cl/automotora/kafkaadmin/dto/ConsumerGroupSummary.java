package cl.automotora.kafkaadmin.dto;

public record ConsumerGroupSummary(String groupId, String state, int members) {
}
