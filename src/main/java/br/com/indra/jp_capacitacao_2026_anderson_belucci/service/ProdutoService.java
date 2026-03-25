package br.com.indra.jp_capacitacao_2026_anderson_belucci.service;

import br.com.indra.jp_capacitacao_2026_anderson_belucci.exception.ProdutoNaoEncontradoException;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.exception.ProdutoNomeInvalidoException;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.Produto;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.repository.ProdutoRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    public Produto salve(Produto produto) {
        return produtoRepository.save(produto);
    }

    public Produto findById(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
    }

    public List<Produto> findAll() {
        return produtoRepository.findAll();
    }

    public void deleteById(Long id) {
        Produto produto = findById(id);
        produtoRepository.delete(produto);
    }

    public Produto save(@Valid Produto produto) {
        if (produto.getNome() == null || produto.getNome().isBlank()) {
            throw new ProdutoNomeInvalidoException();
        }
        return produtoRepository.save(produto);
    }
}
