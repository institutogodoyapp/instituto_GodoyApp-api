package com.alangodoy.studioApp.infrastructure.infraEscola.entity;



import com.alangodoy.studioApp.infrastructure.enums.escola.StatusReposicao;
import com.alangodoy.studioApp.infrastructure.enums.escola.TipoAula;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "reposicoes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reposicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aula_original_id", nullable = false)
    private Aula aulaOriginal;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "aula_reposicao_id", nullable = false)
    private Aula aulaReposicao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoAula tipoAula;

    @Column(name = "nova_data_hora", nullable = true)
    private LocalDateTime novaDataHora;

    @Column(nullable = false)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatusReposicao status = StatusReposicao.PENDENTE; // Valor inicial mais adequado

    @Column(name = "data_solicitacao", nullable = false)
    @Builder.Default
    private LocalDateTime dataSolicitacao = LocalDateTime.now();

    @Column(name = "data_realizacao")
    private LocalDateTime dataRealizacao;

    @Builder.Default
// Novo (com padrão Observer)
    @OneToMany(mappedBy = "reposicao", cascade = CascadeType.ALL)
    private List<HistoricoStatusReposicao> historico = new ArrayList<>();

    // Método para alterar status com histórico
    public void setStatus(StatusReposicao novoStatus) {
        if (this.status != novoStatus) {
            HistoricoStatusReposicao historicoRepos = new HistoricoStatusReposicao();
            historicoRepos.setDataAlteracao(LocalDateTime.now());
            historicoRepos.setStatusAnterior(this.status);
            historicoRepos.setNovoStatus(novoStatus);
            historicoRepos.setReposicao(this);
            this.historico.add(historicoRepos);

            this.status = novoStatus;

            if (novoStatus == StatusReposicao.REALIZADA) {
                this.dataRealizacao = LocalDateTime.now();
            }
        }
    }

}

