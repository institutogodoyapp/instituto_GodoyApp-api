package com.alangodoy.studioApp.business.escola.dto.in.progresso;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConclusaoTopicoRequestDTO {
    @NotBlank
    private String observacoes;
}

