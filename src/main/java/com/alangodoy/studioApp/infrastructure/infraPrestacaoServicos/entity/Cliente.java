package com.alangodoy.studioApp.infrastructure.infraPrestacaoServicos.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.*;

import java.time.LocalDate;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "cliente")

public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nome;

    @Email
    @Column(unique = true)
    private String email;

    private String telefone;
    private String observacao;
    @Builder.Default
    private Boolean ativo = true;
    private LocalDate dataCadastro;


    // Getters e Setters
}
