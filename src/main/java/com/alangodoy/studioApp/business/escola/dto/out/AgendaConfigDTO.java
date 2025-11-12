package com.alangodoy.studioApp.business.escola.dto.out;

import lombok.*;

import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgendaConfigDTO {

    private Long id;
    private LocalTime horaInicio;
    private LocalTime horaFim;
    private Integer duracaoAulaMinutos;


}
