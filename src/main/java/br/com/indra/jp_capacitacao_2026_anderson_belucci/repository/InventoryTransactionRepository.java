package br.com.indra.jp_capacitacao_2026_anderson_belucci.repository;

import br.com.indra.jp_capacitacao_2026_anderson_belucci.model.InventarioTransicao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryTransactionRepository extends JpaRepository<InventarioTransicao, Long> {
    List<InventarioTransicao> findByProdutoIdOrderByDataHoraDesc(Long produtoId);
}
