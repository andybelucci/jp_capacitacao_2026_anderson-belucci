package br.com.indra.jp_capacitacao_2026_anderson_belucci.service;

import br.com.indra.jp_capacitacao_2026_anderson_belucci.exception.*;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.*;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.repository.EstoqueRepository;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final CarrinhoService carrinhoService;
    private final EstoqueService estoqueService;
    private final EstoqueRepository estoqueRepository;

    public PedidoService(PedidoRepository pedidoRepository,
            CarrinhoService carrinhoService,
            EstoqueService estoqueService,
            EstoqueRepository estoqueRepository) {
        this.pedidoRepository = pedidoRepository;
        this.carrinhoService = carrinhoService;
        this.estoqueService = estoqueService;
        this.estoqueRepository = estoqueRepository;
    }

    public Pedido findById(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new PedidoNaoEncontradoException(id));
    }

    public List<Pedido> findAll() {
        return pedidoRepository.findAll();
    }

    /**
     * Cria um pedido a partir de um carrinho ABERTO.
     * O fluxo:
     * 1. Valida estoque para todos os itens
     * 2. Deduz estoque via InventoryTransaction (SAIDA)
     * 3. Marca o carrinho como FINALIZADO
     * 4. Cria o Pedido em status PENDENTE com snapshot dos itens
     */
    @Transactional
    public Pedido criarDo(Long carrinhoId) {
        Carrinho carrinho = carrinhoService.findById(carrinhoId);

        if (carrinho.getStatus() == StatusCarrinho.FINALIZADO) {
            throw new CarrinhoFinalizadoException(carrinhoId);
        }
        if (carrinho.getItens().isEmpty()) {
            throw new CarrinhoVazioException(carrinhoId);
        }

        // Valida estoque antes de qualquer deducao
        for (CarrinhoItem item : carrinho.getItens()) {
            Estoque estoque = estoqueRepository.findByProdutoId(item.getProduto().getId())
                    .orElseThrow(() -> new EstoqueInsuficienteException(
                            item.getProduto().getId(), 0, item.getQuantidade()));

            if (estoque.getQuantidadeAtual() < item.getQuantidade()) {
                throw new EstoqueInsuficienteException(
                        item.getProduto().getId(),
                        estoque.getQuantidadeAtual(),
                        item.getQuantidade());
            }
        }

        // Deduz estoque e registra transacoes SAIDA
        for (CarrinhoItem item : carrinho.getItens()) {
            estoqueService.registrarSaida(
                    item.getProduto(),
                    item.getQuantidade(),
                    "Pedido gerado pelo Carrinho #" + carrinhoId);
        }

        // Finaliza o carrinho
        carrinho.setStatus(StatusCarrinho.FINALIZADO);

        // Cria o Pedido
        Pedido pedido = new Pedido();
        pedido.setCarrinho(carrinho);
        pedido.setStatus(StatusPedido.PENDENTE);
        pedido.setCriadoEm(LocalDateTime.now());
        pedido.setAtualizadoEm(LocalDateTime.now());
        pedido.setTotal(carrinho.getTotal());

        // Copia os itens do carrinho como snapshot do pedido
        for (CarrinhoItem carrinhoItem : carrinho.getItens()) {
            PedidoItem pedidoItem = new PedidoItem();
            pedidoItem.setPedido(pedido);
            pedidoItem.setProduto(carrinhoItem.getProduto());
            pedidoItem.setQuantidade(carrinhoItem.getQuantidade());
            pedidoItem.setPrecoUnitario(carrinhoItem.getPrecoUnitario());
            pedido.getItens().add(pedidoItem);
        }

        return pedidoRepository.save(pedido);
    }

    /**
     * PENDENTE → CONFIRMADO
     * Representa a confirmação do pagamento.
     */
    @Transactional
    public Pedido confirmar(Long id) {
        Pedido pedido = findById(id);
        if (pedido.getStatus() != StatusPedido.PENDENTE) {
            throw new PedidoTransicaoInvalidaException(pedido.getStatus().name(), "CONFIRMADO");
        }
        pedido.setStatus(StatusPedido.CONFIRMADO);
        pedido.setAtualizadoEm(LocalDateTime.now());
        return pedidoRepository.save(pedido);
    }

    /**
     * CONFIRMADO → ENVIADO
     * Representa o despacho do pedido para entrega.
     */
    @Transactional
    public Pedido enviar(Long id) {
        Pedido pedido = findById(id);
        if (pedido.getStatus() != StatusPedido.CONFIRMADO) {
            throw new PedidoTransicaoInvalidaException(pedido.getStatus().name(), "ENVIADO");
        }
        pedido.setStatus(StatusPedido.ENVIADO);
        pedido.setAtualizadoEm(LocalDateTime.now());
        return pedidoRepository.save(pedido);
    }

    /**
     * ENVIADO → ENTREGUE
     * Representa a confirmação da entrega ao cliente.
     */
    @Transactional
    public Pedido entregar(Long id) {
        Pedido pedido = findById(id);
        if (pedido.getStatus() != StatusPedido.ENVIADO) {
            throw new PedidoTransicaoInvalidaException(pedido.getStatus().name(), "ENTREGUE");
        }
        pedido.setStatus(StatusPedido.ENTREGUE);
        pedido.setAtualizadoEm(LocalDateTime.now());
        return pedidoRepository.save(pedido);
    }

    /**
     * PENDENTE ou CONFIRMADO → CANCELADO
     * Reverte o estoque deduzido via transacao ENTRADA.
     */
    @Transactional
    public Pedido cancelar(Long id) {
        Pedido pedido = findById(id);

        if (pedido.getStatus() == StatusPedido.ENVIADO || pedido.getStatus() == StatusPedido.ENTREGUE
                || pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new PedidoTransicaoInvalidaException(pedido.getStatus().name(), "CANCELADO");
        }

        // Reverte o estoque
        for (PedidoItem item : pedido.getItens()) {
            estoqueService.adicionarEntrada(
                    item.getProduto().getId(),
                    item.getQuantidade(),
                    "Cancelamento do Pedido #" + id);
        }

        pedido.setStatus(StatusPedido.CANCELADO);
        pedido.setAtualizadoEm(LocalDateTime.now());
        return pedidoRepository.save(pedido);
    }
}
