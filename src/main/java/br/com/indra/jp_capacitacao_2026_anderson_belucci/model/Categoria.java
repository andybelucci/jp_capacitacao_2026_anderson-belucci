package br.com.indra.jp_capacitacao_2026_anderson_belucci.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome",  nullable = false,  unique = true)
    private String nome;

    @Column(name = "descricao",   nullable = false,  unique = true)
    private String descricao;

    @OneToMany(mappedBy = "categoria",  cascade = CascadeType.ALL)
    public List<Produto> produtos = new ArrayList<>();

}
