package com.alangodoy.studioApp.business.escola.dto.in;


import com.alangodoy.studioApp.business.escola.dto.in.aluno.MensalidadeRequestDTO;

import com.alangodoy.studioApp.infrastructure.enums.escola.StatusMensalidade;
import lombok.*;

import java.time.LocalDate;


@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StatusMensalidadeHistoricoRequestDTO {


    private Long id;
    private StatusMensalidade statusAnterior;
    private StatusMensalidade statusNovo;
    private LocalDate dataModificacao;
    private MensalidadeRequestDTO mensalidade;
}
