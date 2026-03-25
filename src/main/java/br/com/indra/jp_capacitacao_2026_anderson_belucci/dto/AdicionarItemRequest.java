package br.com.indra.jp_capacitacao_2026_anderson_belucci.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AdicionarItemRequest(
        @NotNull Long produtoId,
        @NotNull @Min(1) Integer quantidade) {
}
