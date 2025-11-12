package com.alangodoy.studioApp.business.escola.converter.conteudo;


import com.alangodoy.studioApp.business.escola.dto.in.conteudo.TopicoRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.conteudo.TopicoResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Topico;
import org.springframework.stereotype.Component;

@Component
public class TopicoConverter {

    public TopicoResponseDTO toTopicoDTO(Topico topico) {
        TopicoResponseDTO dto = new TopicoResponseDTO();
        dto.setId(topico.getId());
        dto.setNome(topico.getNome());
        dto.setOrdem(topico.getOrdem());
        dto.setStatus(topico.getStatus() == null ? StatusSoft.CRIADO : topico.getStatus());
        dto.setAtivo(topico.getAtivo());
        return dto;
    }

    public Topico toTopicoEntity(TopicoRequestDTO dto) {
        Topico topico = new Topico();
        topico.setId(dto.getId());
        topico.setNome(dto.getNome());
        topico.setOrdem(dto.getOrdem());
        topico.setStatus(dto.getStatus() == null ? StatusSoft.CRIADO : dto.getStatus());
        topico.setAtivo(dto.getAtivo());
        return topico;
    }
}
