package com.alangodoy.studioApp.infrastructure.infraEscola.entity;

import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.progresso.ProgressoAluno;
import jakarta.persistence.*;
import lombok.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "aluno_instrumento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlunoInstrumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long numeroMatricula;
    // Aluno dono da matrícula
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    // Instrumento que ele está estudando
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instrumento_id", nullable = false)
    private Instrumento instrumento;

    // Professor responsável por esse instrumento para esse aluno
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professor_id", nullable = false)
    private Professor professor;

    // Dia/horário fixos desse instrumento para esse aluno
    @Enumerated(EnumType.STRING)
    @Column(name = "dia_semana_aula", nullable = false)
    private DayOfWeek diaSemanaAula;

    @Column(nullable = false)
    @Builder.Default
    private boolean ativo = true;

    @Column(name = "horario_aula", nullable = false)
    private LocalTime horarioAula;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatusSoft statusEntity = StatusSoft.CRIADO;


    private LocalDate dataMatricula;

    @OneToMany(mappedBy = "alunoInstrumento", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<Aula> aulas = new HashSet<>();

    @OneToOne(mappedBy = "alunoInstrumento", cascade = CascadeType.ALL)
    private ProgressoAluno progressoAluno;
}
