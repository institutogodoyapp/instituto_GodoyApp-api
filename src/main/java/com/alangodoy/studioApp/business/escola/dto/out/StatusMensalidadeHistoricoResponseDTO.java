package com.alangodoy.studioApp.business.escola.dto.out;


import com.alangodoy.studioApp.business.escola.dto.out.aluno.MensalidadeResponseDTO;

import com.alangodoy.studioApp.infrastructure.enums.escola.StatusMensalidade;
import lombok.*;

import java.time.LocalDate;


@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StatusMensalidadeHistoricoResponseDTO {



    private StatusMensalidade statusAnterior;
    private StatusMensalidade statusNovo;


    private LocalDate dataModificacao;
    private MensalidadeResponseDTO mensalidade;
}
