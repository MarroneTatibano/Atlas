package com.atlas.atlas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MovimentacaoEstoqueRequest(
        @Schema(example = "5")
        @NotNull @Positive Integer quantidade
) {
}
