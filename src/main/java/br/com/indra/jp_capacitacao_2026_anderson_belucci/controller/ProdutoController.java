package br.com.indra.jp_capacitacao_2026_anderson_belucci.controller;

import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.Produto;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.service.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {
    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping
    public List<Produto> list() {
        return produtoService.findAll();
    }

    @GetMapping("/{id}")
    public Produto findById(@PathVariable Long id) {
        return produtoService.findById(id);
    }

    @PostMapping
    public Produto create(@Valid @RequestBody Produto produto) {
        return produtoService.save(produto);
    }

    @PutMapping("/{id}")
    public Produto update(@PathVariable Long id, @Valid @RequestBody Produto produto) {
        Produto existente = produtoService.findById(id);
        existente.setNome(produto.getNome());
        return produtoService.save(produto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        produtoService.deleteById(id);
    }
}
