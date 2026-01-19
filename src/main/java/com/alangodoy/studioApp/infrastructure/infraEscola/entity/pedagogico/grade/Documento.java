package com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "documento")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String caminho;
    private String tipo; // "PDF" ou "DOCX"
    private long tamanho;
    @Builder.Default
    private Boolean ativo = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topico_id", nullable = false)
    private Topico topico;  // ← CHAVE ESTRANGEIRA


}


