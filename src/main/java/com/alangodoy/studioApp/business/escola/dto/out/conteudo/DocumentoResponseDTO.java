package com.alangodoy.studioApp.business.escola.dto.out.conteudo;

import com.alangodoy.studioApp.business.escola.dto.in.conteudo.TopicoRequestDTO;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DocumentoResponseDTO {


    private Long id;
    private String nome;
    private String caminho;
    private String tipo; // "PDF" ou "DOCX"
    private long tamanho;
    private Boolean ativo;


}
