package br.com.indra.jp_capacitacao_2026_anderson_belucci.controller;

import br.com.indra.jp_capacitacao_2026_anderson_belucci.dto.AdicionarItemRequest;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.Carrinho;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.service.CarrinhoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/carrinhos")
public class CarrinhoController {

    private final CarrinhoService carrinhoService; 

    public CarrinhoController(CarrinhoService carrinhoService) {
        this.carrinhoService = carrinhoService; 
    }

    @PostMapping
    public ResponseEntity<Carrinho> criarCarrinho() {
        return ResponseEntity.status(HttpStatus.CREATED).body(carrinhoService.criarCarrinho());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Carrinho> buscarCarrinho(@PathVariable Long id) {
        return ResponseEntity.ok(carrinhoService.findById(id));
    }

    @PostMapping("/{id}/itens")
    public ResponseEntity<Carrinho> adicionarItem(
            @PathVariable Long id,
            @Valid @RequestBody AdicionarItemRequest request) {
        Carrinho carrinho = carrinhoService.adicionarItem(id, request.produtoId(), request.quantidade());
        return ResponseEntity.ok(carrinho);
    }

    @DeleteMapping("/{carrinhoId}/itens/{itemId}")
    public ResponseEntity<Carrinho> removerItem(
            @PathVariable Long carrinhoId,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(carrinhoService.removerItem(carrinhoId, itemId));
    }

    @PostMapping("/{id}/finalizar")
    public ResponseEntity<Carrinho> finalizar(@PathVariable Long id) {
        return ResponseEntity.ok(carrinhoService.finalizar(id));
    }
}
