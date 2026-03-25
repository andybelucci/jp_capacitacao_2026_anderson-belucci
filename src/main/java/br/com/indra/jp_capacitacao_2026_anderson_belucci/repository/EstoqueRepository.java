package br.com.indra.jp_capacitacao_2026_anderson_belucci.repository;

import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.Estoque;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstoqueRepository extends JpaRepository<Estoque, Long> {
    Optional<Estoque> findByProdutoId(Long produtoId);
}
