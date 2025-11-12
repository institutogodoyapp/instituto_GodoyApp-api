package com.alangodoy.studioApp.infrastructure.infraLoja.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "produto")
public class Produto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false)
    private Double custo;

    @Column(nullable = false)
    private Double precoVenda;

    @Column(nullable = false)
    private Integer quantidadeEstoque;

    @Column(nullable = false)
    private LocalDate dataCadastro;

    @ManyToOne
    @JoinColumn(name = "fornecedorId", nullable = true)
    private Fornecedor fornecedor;

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false)
    private Integer estoqueMinimo;

    @OneToMany(mappedBy = "produto", cascade = CascadeType.ALL)
    @Builder.Default
    private List<MovimentacaoEstoque> movimentacoes = new ArrayList<>();

    @Column(name = "ativo", nullable = false)
    @Builder.Default
    private boolean ativo = true;




    // Getters e Setters
}
