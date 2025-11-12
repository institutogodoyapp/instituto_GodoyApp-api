package com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity.financeiro;

import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categoria_despesa_servico")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class CategoriaDespesa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String nome;

    private String descricao;
    @Builder.Default
    private Boolean ativo = true;
    private StatusSoft status;

    @OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Despesa> despesas = new ArrayList<>();
}
