package br.com.indra.jp_capacitacao_2026_anderson_belucci.exception;

public class ProdutoNomeInvalidoException extends RuntimeException {
    public ProdutoNomeInvalidoException() {
        super("O nome do produto não pode ser vazio ou em branco.");
    }
}
