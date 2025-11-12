package com.alangodoy.studioApp.business.escola.dto.out.aluno;


import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;



@Data
public class ConfigResponseDTO {

    private BigDecimal valorMensalidade;
    private Integer diaVencimento;
    private LocalDate ultimaAtualizacao;





}
