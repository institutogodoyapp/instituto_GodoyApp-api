package com.alangodoy.studioApp.business.prestacoesServicos.dtos.in;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClienteResquestDTO {

    private Long id;
    private String nome;
    private String email;
    private String telefone;
    private String observacao;
    @Builder.Default
    private Boolean ativo = true;
    private LocalDate dataCadastro;
    private Double totalGasto;
    private Integer pedidosRealizados;


}
