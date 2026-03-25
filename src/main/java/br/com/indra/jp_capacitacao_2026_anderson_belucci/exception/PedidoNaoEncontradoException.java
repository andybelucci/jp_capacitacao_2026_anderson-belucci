package br.com.indra.jp_capacitacao_2026_anderson_belucci.exception;

public class PedidoNaoEncontradoException extends RuntimeException {
    public PedidoNaoEncontradoException(Long id) {
        super("Pedido com id " + id + " não encontrado.");
    }
}
