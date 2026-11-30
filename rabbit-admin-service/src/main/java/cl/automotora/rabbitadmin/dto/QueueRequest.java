package cl.automotora.rabbitadmin.dto;

import jakarta.validation.constraints.NotBlank;

public record QueueRequest(@NotBlank String name, Boolean durable) {
}
