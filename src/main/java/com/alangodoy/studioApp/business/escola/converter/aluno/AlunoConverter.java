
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


    private final AulaConverter aulaConverter;
    private final MensalidadeConverter mensalidadeConverter;
    private final InstrumentoConverter instrumentoConverter;
    private final ProfessorConverter professorConverter;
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

        AlunoResponseDTO dto = new AlunoResponseDTO();
        dto.setId(entity.getId());
        dto.setNome(entity.getNome());
        dto.setCpf(entity.getCpf());
        dto.setEmail(entity.getEmail());
        dto.setTelefone(entity.getTelefone());
        dto.setTelefoneResponsavel(entity.getTelefoneResponsavel());
        dto.setAtivo(entity.isAtivo());
        dto.setDataCadastro(entity.getDataCadastro());
        dto.setStatusEntity(entity.getStatusEntity() == null ? StatusSoft.CRIADO : entity.getStatusEntity());
        if(mensalidade.isPresent()) {

            LocalDate vencimento = mensalidade.get().getDataVencimento();
            Integer diaVencimento = vencimento != null ? vencimento.getDayOfMonth() : null;

            dto.setValorMensalidade(mensalidade.get().getValor());
            dto.setVencimentoMensalidade(diaVencimento);

            dto.setMensalidades(mensalidade.stream()
                    .map(mensalidadeConverter::toDTO)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet()));
        }



        // Conversões aninhadas usando os outros converters
        if (entity.getInstrumentosAluno() != null) {
            dto.setInstrumentos(alunoInstrumentoConverter.toDTOList(entity.getInstrumentosAluno()));
        }





        return dto;
    }


}