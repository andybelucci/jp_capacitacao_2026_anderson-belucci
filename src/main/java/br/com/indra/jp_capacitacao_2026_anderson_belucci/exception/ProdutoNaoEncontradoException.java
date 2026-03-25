package br.com.indra.jp_capacitacao_2026_anderson_belucci.exception;

public class ProdutoNaoEncontradoException extends RuntimeException {
    public ProdutoNaoEncontradoException(Long id) {
        super("Produto com id " + id + " não encontrado.");
    }
}
