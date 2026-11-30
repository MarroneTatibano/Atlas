package com.atlas.atlas.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ProdutoRequest(
        @Schema(example = "Dipirona 500mg c/10")
        @NotBlank String nome,

        @Schema(example = "3.49")
        @NotNull @Positive BigDecimal preco,

        @Schema(description = "Estoque inicial", example = "20")
        @NotNull @PositiveOrZero Integer estoque,

        @Schema(description = "Opcional. Abaixo deste valor o produto entra no alerta. Padrão: 0", example = "10")
        @PositiveOrZero Integer estoqueMinimo,

        @Schema(description = "Opcional", example = "1")
        Long categoriaId
) {
}
