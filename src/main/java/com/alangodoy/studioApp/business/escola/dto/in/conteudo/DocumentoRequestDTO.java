package com.alangodoy.studioApp.business.escola.dto.in.conteudo;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DocumentoRequestDTO {


    private Long id;
    private String nome;
    private String caminho;
    private String tipo; // "PDF" ou "DOCX"
    private long tamanho;
    private TopicoRequestDTO topico;  // ← CHAVE ESTRANGEIRA
}
