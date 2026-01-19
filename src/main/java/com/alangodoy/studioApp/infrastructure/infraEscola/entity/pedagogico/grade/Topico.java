package com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade;

import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "topicos")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Topico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String nome;
    private StatusSoft status;
    @Column(nullable = false)
    private Integer ordem;

    @Column(length = 1000)
    private String observacoes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disciplina_id", nullable = false, foreignKey = @ForeignKey(name = "fk_topico_disciplina"))
    private Disciplina disciplina;

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativo = true;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Documento> docs = new ArrayList<>();


}
