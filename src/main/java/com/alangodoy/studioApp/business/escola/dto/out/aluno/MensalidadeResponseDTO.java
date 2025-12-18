package com.alangodoy.studioApp.business.escola.dto.out.aluno;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusMensalidade;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MensalidadeResponseDTO {

    private Long id;
    private AlunoResponseDTO aluno;
    private String alunoNome;
    private Long alunoId;
    private String instrumentoNome;
    private BigDecimal valor;
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataVencimento;
    private Boolean ativo;
    private StatusMensalidade statusMensalidade;
    private LocalDateTime dataUltimaAtualizacao;
    @JsonFormat(pattern = "dd/MM/yyyy")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private LocalDate dataPagamento;
    @Builder.Default
    private StatusMensalidade status = StatusMensalidade.ABERTA;



    // Getters e Setters
}