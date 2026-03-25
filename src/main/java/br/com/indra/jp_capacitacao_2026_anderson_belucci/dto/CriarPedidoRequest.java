package br.com.indra.jp_capacitacao_2026_anderson_belucci.dto;

import jakarta.validation.constraints.NotNull;

public record CriarPedidoRequest(
        @NotNull Long carrinhoId) {
}
