package com.alangodoy.studioApp.infrastructure.infraLoja.entity;

import jakarta.persistence.*;
import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "fornecedor")
public class Fornecedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    @Column(nullable = true)
    @Builder.Default
    private Integer produtosEmEstoque = 0;

    public void incrementarQuantidadeProdutosEmEstoque() { // Removi o parâmetro Aluno que não era usado
        if (this.produtosEmEstoque == null) {
            this.produtosEmEstoque = 0;
        }
        this.produtosEmEstoque++;
    }

    public void decrementarQuantidadeProdutosEmEstoque() {
        if (this.produtosEmEstoque == null || this.produtosEmEstoque <= 0) {
            this.produtosEmEstoque = 0;
            return;
        }
        this.produtosEmEstoque--;
    }

}
