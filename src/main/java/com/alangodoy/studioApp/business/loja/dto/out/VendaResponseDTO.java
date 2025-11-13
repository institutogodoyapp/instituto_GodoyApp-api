package com.alangodoy.studioApp.business.loja.dto.out;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VendaResponseDTO {
    private Long id;
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    private LocalDateTime data;
    private BigDecimal valorTotal;
    private List<ItemVendaResponseDTO> itens;
    private String clienteNome;


    // Getters e Setters
}

