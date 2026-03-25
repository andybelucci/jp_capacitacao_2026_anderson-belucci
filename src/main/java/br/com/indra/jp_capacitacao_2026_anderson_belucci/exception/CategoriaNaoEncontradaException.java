package br.com.indra.jp_capacitacao_2026_anderson_belucci.exception;

public class CategoriaNaoEncontradaException extends RuntimeException {
    public CategoriaNaoEncontradaException(Long id) {
        super("Categoria com id " + id + " não encontrada.");
    }
}
