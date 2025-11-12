package com.alangodoy.studioApp.infrastructure.infraEscola.entity;



import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.ConteudoProgramatico;
import com.alangodoy.studioApp.infrastructure.enums.escola.InstrumentoTipo;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.Set;



@Entity
@Table(name = "instrumentos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Slf4j
public class Instrumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InstrumentoTipo tipo;

    @Column(nullable = false)
    @Builder.Default
    private boolean ativo = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusSoft statusEntity;

    @Builder.Default
    private Integer quantidadeDeAluno = 0; // Inicializa com 0

    @OneToMany(mappedBy = "instrumento", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @Builder.Default
    private Set<ConteudoProgramatico> conteudoProgramatico = new HashSet<>(); // Mudar para Set

    @Transient
    public ConteudoProgramatico getConteudoAtivo() {
        log.info("getConteudoAtivo - Quantidade de conteúdos: {}",
                this.conteudoProgramatico != null ? this.conteudoProgramatico.size() : 0);

        if (this.conteudoProgramatico == null || this.conteudoProgramatico.isEmpty()) {
            log.warn("Nenhum conteúdo programático encontrado");
            return null;
        }

        // Log detalhado de todos os conteúdos
        for (ConteudoProgramatico conteudo : this.conteudoProgramatico) {
            log.info("Conteudo ID: {}, Ativo: {}, Nome: {}",
                    conteudo != null ? conteudo.getId() : "null",
                    conteudo != null ? conteudo.getAtivo() : "null",
                    conteudo != null ? conteudo.getStatus() : "null");

            if (conteudo != null && conteudo.getAtivo()) {
                log.info("Conteúdo ativo encontrado: ID {}", conteudo.getId());
                return conteudo;
            }
        }

        log.warn("Nenhum conteúdo programático ativo encontrado");
        return null;
    }

    public void incrementarQuantidadeAlunos() { // Removi o parâmetro Aluno que não era usado
        if (this.quantidadeDeAluno == null) {
            this.quantidadeDeAluno = 0;
        }
        this.quantidadeDeAluno++;
    }

    public void decrementarQuantidadeAlunos() {
        if (this.quantidadeDeAluno == null || this.quantidadeDeAluno <= 0) {
            this.quantidadeDeAluno = 0;
            return;
        }
        this.quantidadeDeAluno--;
    }


}



