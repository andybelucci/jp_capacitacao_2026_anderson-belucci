package br.com.indra.jp_capacitacao_2026_anderson_belucci.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "produto")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "descricao", nullable = false)
    private String descricao;

    @NotNull
    @DecimalMin(value = "0.01", message = "Preço deve ser maior que 0")
    @Column(name = "preco", nullable = false)
    private BigDecimal preco;

    @NotBlank
    @Column(name = "codigo_barras", nullable = false)
    private String codigoBarras;

    @ManyToOne
    @JoinColumn(name = "categoria_id",  nullable = false)
    private Categoria categoria;
    
}