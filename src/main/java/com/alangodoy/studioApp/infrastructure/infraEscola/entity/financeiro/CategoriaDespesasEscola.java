package com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro;

import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categoria_despesas_escola")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class CategoriaDespesasEscola {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String nome;

    private String descricao;
    @Builder.Default
    private boolean ativo = true;
    private StatusSoft status;

    @OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DespesasEscola> despesas = new ArrayList<>();
}
