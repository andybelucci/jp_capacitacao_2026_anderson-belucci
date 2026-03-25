package br.com.indra.jp_capacitacao_2026_anderson_belucci.exception;

public class CategoriaComProdutosException extends RuntimeException {
    public CategoriaComProdutosException(Long id) {
        super("Categoria com id " + id + " possui produtos associados e não pode ser excluída.");
    }
}
