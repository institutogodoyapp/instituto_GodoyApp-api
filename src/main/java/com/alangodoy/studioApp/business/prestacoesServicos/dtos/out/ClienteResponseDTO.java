package com.alangodoy.studioApp.business.prestacoesServicos.dtos.out;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClienteResponseDTO {

    private Long id;

    private String nome;
    private String email;
    private String telefone;
    private String observacao;
    private Boolean ativo;
    private LocalDate dataCadastro;
    private Double totalGasto;
    private Integer pedidosRealizados;


}
