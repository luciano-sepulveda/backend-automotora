package cl.automotora.rabbitadmin.dto;

public record QueueSummary(String name, String vhost, Integer messages, Integer consumers, Boolean durable) {
}
