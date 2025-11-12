package com.alangodoy.studioApp.business.loja.dto.out;



import com.alangodoy.studioApp.infrastructure.enums.loja.TipoMovimentacao;
import lombok.*;

import java.time.LocalDateTime;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MovimentacaoEstoqueResponseDTO {

    private String produtoNome;
    private Integer quantidade;
    private TipoMovimentacao tipo;
    private LocalDateTime data;

    // Getters e Setters
}
