package com.atlas.atlas.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ProdutoAtualizacaoRequest(
        @Schema(example = "Dipirona 500mg c/10")
        @NotBlank String nome,

        @Schema(example = "3.49")
        @NotNull @Positive BigDecimal preco,

        @Schema(description = "Opcional. Se não for enviado, mantém o valor atual", example = "10")
        @PositiveOrZero Integer estoqueMinimo,

        @Schema(description = "Opcional", example = "1")
        Long categoriaId
) {
}
