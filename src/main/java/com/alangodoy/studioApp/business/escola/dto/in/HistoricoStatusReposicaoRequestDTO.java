package com.alangodoy.studioApp.business.escola.dto.in;


import com.alangodoy.studioApp.infrastructure.enums.escola.StatusReposicao;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HistoricoStatusReposicaoRequestDTO {

    private Long id;
    private LocalDateTime dataAlteracao;
    private StatusReposicao statusAnterior;
    private StatusReposicao novoStatus;
}
