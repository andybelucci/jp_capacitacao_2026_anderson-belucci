package br.com.indra.jp_capacitacao_2026_anderson_belucci.controller;

import br.com.indra.jp_capacitacao_2026_anderson_belucci.dto.CriarPedidoRequest;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.Pedido;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    /** Cria um pedido a partir de um carrinho ABERTO */
    @PostMapping
    public ResponseEntity<Pedido> criar(@Valid @RequestBody CriarPedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.criarDo(request.carrinhoId()));
    }

    /** Busca um pedido pelo id */
    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.findById(id));
    }

    /** Lista todos os pedidos */
    @GetMapping
    public ResponseEntity<List<Pedido>> listar() {
        return ResponseEntity.ok(pedidoService.findAll());
    }

    /** PENDENTE → CONFIRMADO: pagamento confirmado */
    @PostMapping("/{id}/confirmar")
    public ResponseEntity<Pedido> confirmar(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.confirmar(id));
    }

    /** CONFIRMADO → ENVIADO: pedido despachado */
    @PostMapping("/{id}/enviar")
    public ResponseEntity<Pedido> enviar(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.enviar(id));
    }

    /** ENVIADO → ENTREGUE: entrega concluída */
    @PostMapping("/{id}/entregar")
    public ResponseEntity<Pedido> entregar(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.entregar(id));
    }

    /** PENDENTE/CONFIRMADO → CANCELADO: reverte estoque */
    @PostMapping("/{id}/cancelar")
    public ResponseEntity<Pedido> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.cancelar(id));
    }
}
