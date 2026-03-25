package br.com.indra.jp_capacitacao_2026_anderson_belucci.repository;

import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

}
