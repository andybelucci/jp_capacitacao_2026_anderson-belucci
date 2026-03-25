package br.com.indra.jp_capacitacao_2026_anderson_belucci.service;

import br.com.indra.jp_capacitacao_2026_anderson_belucci.exception.CategoriaNaoEncontradaException;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.exception.CategoriaComProdutosException;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.Categoria;
import br.com.indra.jp_capacitacao_2026_anderson_belucci.repository.CategoriaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public Categoria save(Categoria categoria) {
        return categoriaRepository.save(categoria);
    }

    public Categoria findById(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new CategoriaNaoEncontradaException(id));
    }

    public List<Categoria> findAll() {
        return categoriaRepository.findAll();
    }

    public void deleteById(Long id) {
        Categoria categoria = findById(id);
        if (!categoria.getProdutos().isEmpty()) {
            throw new CategoriaComProdutosException(id);
        }
        categoriaRepository.delete(categoria);
    }
}
