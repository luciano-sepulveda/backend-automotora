package cl.automotora.rabbitadmin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ExchangeRequest(@NotBlank String name,
                              @NotBlank @Pattern(regexp = "(?i)direct|fanout|topic|headers") String type,
                              Boolean durable) {
}
