package br.com.indra.jp_capacitacao_2026_anderson_belucci.service;

import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.Estoque;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.InventarioTransicao;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.Produto;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.TipoTransacao;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.repository.EstoqueRepository;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.repository.InventoryTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EstoqueService {

    private final EstoqueRepository estoqueRepository;
    private final InventoryTransactionRepository transacaoRepository;
    private final ProdutoService produtoService;

    public EstoqueService(EstoqueRepository estoqueRepository,
            InventoryTransactionRepository transacaoRepository,
            ProdutoService produtoService) {
        this.estoqueRepository = estoqueRepository;
        this.transacaoRepository = transacaoRepository;
        this.produtoService = produtoService;
    }

    public Estoque findByProduto(Long produtoId) {
        Produto produto = produtoService.findById(produtoId);
        return estoqueRepository.findByProdutoId(produtoId)
                .orElseGet(() -> {
                    Estoque novo = new Estoque();
                    novo.setProduto(produto);
                    novo.setQuantidadeAtual(0);
                    return estoqueRepository.save(novo);
                });
    }

    @Transactional
    public Estoque adicionarEntrada(Long produtoId, int quantidade, String motivo) {
        Estoque estoque = findByProduto(produtoId);
        estoque.setQuantidadeAtual(estoque.getQuantidadeAtual() + quantidade);
        estoqueRepository.save(estoque);

        InventarioTransicao transacao = new InventarioTransicao();
        transacao.setProduto(estoque.getProduto());
        transacao.setTipo(TipoTransacao.ENTRADA);
        transacao.setQuantidade(quantidade);
        transacao.setDataHora(LocalDateTime.now());
        transacao.setMotivo(motivo);
        transacaoRepository.save(transacao);

        return estoque;
    }

    @Transactional
    public void registrarSaida(Produto produto, int quantidade, String motivo) {
        Estoque estoque = estoqueRepository.findByProdutoId(produto.getId())
                .orElseGet(() -> {
                    Estoque novo = new Estoque();
                    novo.setProduto(produto);
                    novo.setQuantidadeAtual(0);
                    return estoqueRepository.save(novo);
                });
        estoque.setQuantidadeAtual(estoque.getQuantidadeAtual() - quantidade);
        estoqueRepository.save(estoque);

        InventarioTransicao transacao = new InventarioTransicao();
        transacao.setProduto(produto);
        transacao.setTipo(TipoTransacao.SAIDA);
        transacao.setQuantidade(quantidade);
        transacao.setDataHora(LocalDateTime.now());
        transacao.setMotivo(motivo);
        transacaoRepository.save(transacao);
    }

    public List<InventarioTransicao> findTransacoesByProduto(Long produtoId) {
        produtoService.findById(produtoId);
        return transacaoRepository.findByProdutoIdOrderByDataHoraDesc(produtoId);
    }
}
