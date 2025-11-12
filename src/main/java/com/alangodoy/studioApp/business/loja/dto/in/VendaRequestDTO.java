package com.alangodoy.studioApp.business.loja.dto.in;


import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VendaRequestDTO {
    private Long id;
    private LocalDateTime data;
    private Double valorTotal;
    private List<ItemVendaRequestDTO> itens;
    private String clienteNome;

    // Getters e Setters
}

