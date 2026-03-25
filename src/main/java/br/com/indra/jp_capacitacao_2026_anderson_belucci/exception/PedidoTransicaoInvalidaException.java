package br.com.indra.jp_capacitacao_2026_anderson_belucci.exception;

public class PedidoTransicaoInvalidaException extends RuntimeException {
    public PedidoTransicaoInvalidaException(String statusAtual, String statusDesejado) {
        super("Não é possível transitar o pedido de '" + statusAtual + "' para '" + statusDesejado + "'.");
    }
}
