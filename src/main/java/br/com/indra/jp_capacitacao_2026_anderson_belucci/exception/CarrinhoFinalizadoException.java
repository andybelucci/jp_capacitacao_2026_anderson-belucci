package br.com.indra.jp_capacitacao_2026_anderson_belucci.exception;

public class CarrinhoFinalizadoException extends RuntimeException {
    public CarrinhoFinalizadoException(Long id) {
        super("Carrinho com id " + id + " já está finalizado e não pode ser alterado.");
    }
}
