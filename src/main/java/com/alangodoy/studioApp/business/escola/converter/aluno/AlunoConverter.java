
package com.alangodoy.studioApp.business.escola.converter.aluno;


import com.alangodoy.studioApp.business.escola.converter.instrumento.InstrumentoConverter;
import com.alangodoy.studioApp.business.escola.dto.in.aluno.AlunoRequestDTO;
import com.alangodoy.studioApp.business.escola.dto.out.aluno.AlunoResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.escola.StatusSoft;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aluno;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.Aula;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.financeiro.Mensalidade;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AlunoConverter {

    private final MensalidadeConverter mensalidadeConverter;
    private final AlunoInstrumentoConverter alunoInstrumentoConverter;

    public Aluno toEntity(AlunoRequestDTO dto) {
        if (dto == null) return null;

        return Aluno.builder()
                .nome(dto.getNome())
                .cpf(dto.getCpf())
                .email(dto.getEmail())
                .ativo(dto.isAtivo())
                .telefoneResponsavel(dto.getTelefoneResponsavel())
                .telefone(dto.getTelefone())
                .dataCadastro(dto.getDataCadastro())
                .statusEntity(dto.getStatusEntity() == null ? StatusSoft.CRIADO : dto.getStatusEntity())
                .build();
    }

    public AlunoResponseDTO toDTO(Aluno entity) {
        if (entity == null) return null;
        Optional<Mensalidade> mensalidade = entity.getMensalidades().stream()
                .filter(m -> m.getDataUltimaAtualizacao() != null)
                .max(Comparator.comparing(Mensalidade::getDataUltimaAtualizacao));

        AlunoResponseDTO.AlunoResponseDTOBuilder builder =
                AlunoResponseDTO.builder()
                        .id(entity.getId())
                        .nome(entity.getNome())
                        .cpf(entity.getCpf())
                        .email(entity.getEmail())
                        .ativo(entity.isAtivo())
                        .telefone(entity.getTelefone())
                        .dataCadastro(entity.getDataCadastro())
                        .telefoneResponsavel(entity.getTelefoneResponsavel())
                        .dataCadastro(entity.getDataCadastro())
                        .statusEntity(entity.getStatusEntity() == null ? StatusSoft.CRIADO : entity.getStatusEntity());

        if (mensalidade.isPresent()) {

            LocalDate vencimento = mensalidade.get().getDataVencimento();
            Integer diaVencimento = vencimento != null ? vencimento.getDayOfMonth() : null;

            builder.valorMensalidade(mensalidade.get().getValor());
            builder.vencimentoMensalidade(diaVencimento);

            builder.mensalidades(mensalidade.stream()
                    .map(mensalidadeConverter::toDTO)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet()));
        }

        if (entity.getInstrumentosAluno() != null) {
            builder.instrumentos(alunoInstrumentoConverter.toDTOList(entity.getInstrumentosAluno()));
        }

        return builder.build();
    }


}