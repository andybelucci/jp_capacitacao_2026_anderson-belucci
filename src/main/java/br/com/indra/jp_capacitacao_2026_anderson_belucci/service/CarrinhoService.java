package br.com.indra.jp_capacitacao_2026_anderson_belucci.service;

import br.com.indra.jp_capacitacao_2026_anderson_belucci.exception.CarrinhoFinalizadoException;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.exception.CarrinhoNaoEncontradoException;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.exception.EstoqueInsuficienteException;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.*;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.repository.CarrinhoItemRepository;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.repository.CarrinhoRepository;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.repository.EstoqueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class CarrinhoService {

    private final CarrinhoRepository carrinhoRepository;
    private final CarrinhoItemRepository itemRepository;
    private final EstoqueRepository estoqueRepository;
    private final ProdutoService produtoService;
    private final EstoqueService estoqueService;

    public CarrinhoService(CarrinhoRepository carrinhoRepository,
            CarrinhoItemRepository itemRepository,
            EstoqueRepository estoqueRepository,
            ProdutoService produtoService,
            EstoqueService estoqueService) {
        this.carrinhoRepository = carrinhoRepository;
        this.itemRepository = itemRepository;
        this.estoqueRepository = estoqueRepository;
        this.produtoService = produtoService;
        this.estoqueService = estoqueService;
    }

    @Transactional
    public Carrinho criarCarrinho() {
        Carrinho carrinho = new Carrinho();
        carrinho.setStatus(StatusCarrinho.ABERTO);
        carrinho.setCriadoEm(LocalDateTime.now());
        return carrinhoRepository.save(carrinho);
    }

    public Carrinho findById(Long id) {
        return carrinhoRepository.findById(id)
                .orElseThrow(() -> new CarrinhoNaoEncontradoException(id));
    }

    @Transactional
    public Carrinho adicionarItem(Long carrinhoId, Long produtoId, int quantidade) {
        Carrinho carrinho = findById(carrinhoId);
        if (carrinho.getStatus() == StatusCarrinho.FINALIZADO) {
            throw new CarrinhoFinalizadoException(carrinhoId);
        }

        Produto produto = produtoService.findById(produtoId);

        Estoque estoque = estoqueRepository.findByProdutoId(produtoId)
                .orElseGet(() -> {
                    Estoque novo = new Estoque();
                    novo.setProduto(produto);
                    novo.setQuantidadeAtual(0);
                    return estoqueRepository.save(novo);
                });

        // Calcula o total já reservado por outros itens do mesmo produto neste carrinho
        int jaNoCarrinho = carrinho.getItens().stream()
                .filter(i -> i.getProduto().getId().equals(produtoId))
                .mapToInt(CarrinhoItem::getQuantidade)
                .sum();

        int disponivel = estoque.getQuantidadeAtual() - jaNoCarrinho;
        if (disponivel < quantidade) {
            throw new EstoqueInsuficienteException(produtoId, disponivel, quantidade);
        }

        // Adiciona ao item existente ou cria novo
        Optional<CarrinhoItem> itemExistente = carrinho.getItens().stream()
                .filter(i -> i.getProduto().getId().equals(produtoId))
                .findFirst();

        if (itemExistente.isPresent()) {
            itemExistente.get().setQuantidade(itemExistente.get().getQuantidade() + quantidade);
        } else {
            CarrinhoItem novoItem = new CarrinhoItem();
            novoItem.setCarrinho(carrinho);
            novoItem.setProduto(produto);
            novoItem.setQuantidade(quantidade);
            novoItem.setPrecoUnitario(produto.getPreco());
            carrinho.getItens().add(novoItem);
        }

        return carrinhoRepository.save(carrinho);
    }

    @Transactional
    public Carrinho removerItem(Long carrinhoId, Long itemId) {
        Carrinho carrinho = findById(carrinhoId);
        if (carrinho.getStatus() == StatusCarrinho.FINALIZADO) {
            throw new CarrinhoFinalizadoException(carrinhoId);
        }
        carrinho.getItens().removeIf(i -> i.getId().equals(itemId));
        return carrinhoRepository.save(carrinho);
    }

    @Transactional
    public Carrinho finalizar(Long carrinhoId) {
        Carrinho carrinho = findById(carrinhoId);
        if (carrinho.getStatus() == StatusCarrinho.FINALIZADO) {
            throw new CarrinhoFinalizadoException(carrinhoId);
        }

        for (CarrinhoItem item : carrinho.getItens()) {
            Estoque estoque = estoqueRepository.findByProdutoId(item.getProduto().getId())
                    .orElseThrow(() -> new EstoqueInsuficienteException(
                            item.getProduto().getId(), 0, item.getQuantidade()));

            if (estoque.getQuantidadeAtual() < item.getQuantidade()) {
                throw new EstoqueInsuficienteException(
                        item.getProduto().getId(), estoque.getQuantidadeAtual(), item.getQuantidade());
            }

            estoqueService.registrarSaida(item.getProduto(), item.getQuantidade(), "Venda - Carrinho #" + carrinhoId);
        }

        carrinho.setStatus(StatusCarrinho.FINALIZADO);
        return carrinhoRepository.save(carrinho);
    }
}
