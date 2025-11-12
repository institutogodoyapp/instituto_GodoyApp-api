package com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;



@Entity
@Table(name = "despesas_escola")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DespesasEscola {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String descricao;
    private BigDecimal valor;
    private LocalDate data;
    private StatusSoft status;

    @Builder.Default
    private boolean ativo = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private CategoriaDespesasEscola categoria;
}
