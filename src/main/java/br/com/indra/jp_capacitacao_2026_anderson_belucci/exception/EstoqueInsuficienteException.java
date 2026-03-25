package br.com.indra.jp_capacitacao_2026_anderson_belucci.exception;

public class EstoqueInsuficienteException extends RuntimeException {
    public EstoqueInsuficienteException(Long produtoId, int disponivel, int solicitado) {
        super("Estoque insuficiente para o produto " + produtoId
                + ". Disponível: " + disponivel + ", Solicitado: " + solicitado + ".");
    }
}
