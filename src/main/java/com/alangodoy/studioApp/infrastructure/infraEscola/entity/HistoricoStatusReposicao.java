package com.alangodoy.studioApp.infrastructure.infraEscola.entity;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusReposicao;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "historico_status_reposicao")
public class HistoricoStatusReposicao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reposicao_id")
    private Reposicao reposicao;

    @Column(nullable = false)
    private LocalDateTime dataAlteracao;

    @Enumerated(EnumType.STRING)
    private StatusReposicao statusAnterior;

    @Enumerated(EnumType.STRING)
    private StatusReposicao novoStatus;
}
