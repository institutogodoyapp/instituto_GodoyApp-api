package com.alangodoy.studioApp.business.escola.dto.out.receita;


import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfigMensalidadeDTO {

        private Long id;
        private BigDecimal valorMensalidade;
        private Integer diaVencimento; // Ex: 10 (para dia 10 de cada mês)
        private LocalDate ultimaAtualizacao;

    }
