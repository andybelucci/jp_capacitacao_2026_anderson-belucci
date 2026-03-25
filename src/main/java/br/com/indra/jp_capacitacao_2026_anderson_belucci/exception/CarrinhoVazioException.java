package br.com.indra.jp_capacitacao_2026_anderson_belucci.exception;

public class CarrinhoVazioException extends RuntimeException {
    public CarrinhoVazioException(Long carrinhoId) {
        super("Carrinho com id " + carrinhoId + " está vazio. Adicione itens antes de criar um pedido.");
    }
}
