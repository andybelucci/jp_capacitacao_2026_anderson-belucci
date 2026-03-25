package br.com.indra.jp_capacitacao_2026_anderson_belucci.exception;

public class CarrinhoNaoEncontradoException extends RuntimeException {
    public CarrinhoNaoEncontradoException(Long id) {
        super("Carrinho com id " + id + " não encontrado.");
    }
}
