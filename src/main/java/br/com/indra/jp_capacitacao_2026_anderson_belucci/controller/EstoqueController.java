package br.com.indra.jp_capacitacao_2026_anderson_belucci.controller;

import br.com.indra.jp_capacitacao_2026_anderson_belucci.dto.EntradaEstoqueRequest;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.Estoque;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.InventarioTransicao;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.service.EstoqueService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/estoque")
public class EstoqueController {

    private final EstoqueService estoqueService;

    public EstoqueController(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @GetMapping("/{produtoId}")
    public ResponseEntity<Estoque> consultarEstoque(@PathVariable Long produtoId) {
        return ResponseEntity.ok(estoqueService.findByProduto(produtoId));
    }

    @PostMapping("/{produtoId}/entrada")
    public ResponseEntity<Estoque> adicionarEntrada(
            @PathVariable Long produtoId,
            @Valid @RequestBody EntradaEstoqueRequest request) {
        Estoque estoque = estoqueService.adicionarEntrada(produtoId, request.quantidade(), request.motivo());
        return ResponseEntity.ok(estoque);
    }

    @GetMapping("/{produtoId}/transacoes")
    public ResponseEntity<List<InventarioTransicao>> listarTransacoes(@PathVariable Long produtoId) {
        return ResponseEntity.ok(estoqueService.findTransacoesByProduto(produtoId));
    }
}
