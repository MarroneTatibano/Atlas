package com.atlas.atlas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record CategoriaRequest(
        @Schema(example = "Medicamentos")
        @NotBlank String nome
) {
}
